package ru.atamanov.springproject.reminder_api.controllers;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ru.atamanov.springproject.reminder_api.models.Reminder;
import ru.atamanov.springproject.reminder_api.models.User;
import ru.atamanov.springproject.reminder_api.services.ReminderService;
import ru.atamanov.springproject.reminder_api.services.UserService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/v1")
public class ReminderController {

    private final ReminderService reminderService;
    private final UserService userService;

    @Autowired
    public ReminderController(ReminderService reminderService, UserService userService) {
        this.reminderService = reminderService;
        this.userService = userService;
    }

    private Integer getUserIdFromJwt(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        User user = userService.findOrCreateByEmail(email);
        return user.getId();
    }

    @GetMapping()
    public Page<Reminder> findAllReminders(@RequestParam(defaultValue = "0") int pageNumber,
                                           @RequestParam(defaultValue = "10") int pageSize,
                                           @AuthenticationPrincipal Jwt jwt) {
        Integer userId = getUserIdFromJwt(jwt);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return reminderService.findRemindersByUserId(userId, pageable);
    }

    @GetMapping("/sort")
    public Page<Reminder> findAllRemindersWithSort(@RequestParam(defaultValue = "0") int pageNumber,
                                                   @RequestParam(defaultValue = "10") int pageSize,
                                                   @RequestParam(defaultValue = "remind") String sortBy,
                                                   @RequestParam(defaultValue = "DESC") String sortDirection,
                                                   @AuthenticationPrincipal Jwt jwt) {
        Integer userId = getUserIdFromJwt(jwt);
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Sort sort = Sort.by(direction, sortBy);
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
        return reminderService.findRemindersByUserId(userId, pageable);
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Reminder createReminder(@RequestBody Reminder reminder,
                                   @AuthenticationPrincipal Jwt jwt) {
        String userEmail = jwt.getClaimAsString("email");

        if (userEmail == null || userEmail.isEmpty()) {
            throw new RuntimeException("Email not found in JWT token");
        }

        User user = userService.findOrCreateByEmail(userEmail);

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            user.setEmail(userEmail); // Устанавливаем email, если его нет
            userService.createUser(user);   // Сохраняем обновленного пользователя
        }

        reminder.setUser(user);

        Reminder createdReminder = reminderService.createReminder(reminder);

        return createdReminder;
    }

    @DeleteMapping("/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReminder(@RequestParam Long id,
                               @AuthenticationPrincipal Jwt jwt) {
        Integer userId = getUserIdFromJwt(jwt);

        Optional<Reminder> reminder = reminderService.findByIdAndUserId(id, userId);
        if (reminder.isEmpty()) {
            throw new EntityNotFoundException("Reminder not found or you don't have permission");
        }

        reminderService.deleteReminderById(id);
    }

    @PutMapping("/edit/{id}")
    public Reminder editReminder(@PathVariable Long id,
                                 @AuthenticationPrincipal Jwt jwt,
                                 @RequestBody Reminder updateReminder) {
        Integer userId = getUserIdFromJwt(jwt);

        Reminder reminder = reminderService.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Reminder not found or you don't have permission"));

        if (updateReminder.getTitle() != null) {
            reminder.setTitle(updateReminder.getTitle());
        }
        if (updateReminder.getDescription() != null) {
            reminder.setDescription(updateReminder.getDescription());
        }
        if (updateReminder.getRemind() != null) {
            reminder.setRemind(updateReminder.getRemind());
        }

        return reminderService.updateReminder(reminder);
    }

    @GetMapping("/search")
    public List<Reminder> searchReminders(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime remind,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = getUserIdFromJwt(jwt);
        return reminderService.searchReminders(userId, title, description, remind);
    }

    @GetMapping("/filter")
    public ResponseEntity<Page<Reminder>> filterReminders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = getUserIdFromJwt(jwt);
        Pageable pageable = PageRequest.of(page, size, Sort.by("remind").ascending());

        Page<Reminder> reminders = reminderService.filterRemindersByUser(userId, start, end, pageable);
        return ResponseEntity.ok(reminders);
    }

    @PostMapping("/user/settings/telegram")
    public ResponseEntity<?> setTelegramUsername(@AuthenticationPrincipal Jwt jwt,
                                                 @RequestParam String telegramUsername) {

        Integer userId = getUserIdFromJwt(jwt);

        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        userService.editTelegramUsername(user.getId(), telegramUsername);

        return ResponseEntity.ok(Map.of(
                "message", "Telegram username сохранен",
                "telegramUsername", telegramUsername
        ));
    }
}