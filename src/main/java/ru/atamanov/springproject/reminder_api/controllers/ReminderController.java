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
import ru.atamanov.springproject.reminder_api.services.AuthService;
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
    private final AuthService authService;
    private final UserService userService;

    @Autowired
    public ReminderController(ReminderService reminderService, AuthService authService, UserService userService) {
        this.reminderService = reminderService;
        this.authService = authService;
        this.userService = userService;
    }

    @GetMapping()
    public Page<Reminder> findAllReminders(@RequestParam(defaultValue = "0") int pageNumber,
                                           @RequestParam(defaultValue = "10") int pageSize,
                                           @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authService.getCurrentUserId(jwt);
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        return reminderService.findRemindersByUserId(userId, pageable);
    }

    @GetMapping("/sort")
    public Page<Reminder> findAllRemindersWithSort(@RequestParam(defaultValue = "0") int pageNumber,
                                                   @RequestParam(defaultValue = "10") int pageSize,
                                                   @RequestParam(defaultValue = "remind") String sortBy,
                                                   @RequestParam(defaultValue = "DESC") String sortDirection,
                                                   @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authService.getCurrentUserId(jwt);
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        Sort sort = Sort.by(direction, sortBy);
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);
        return reminderService.findRemindersByUserId(userId, pageable);
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Reminder createReminder(@RequestBody Reminder reminder,
                                   @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authService.getCurrentUserId(jwt);
        return reminderService.createReminder(reminder, userId);
    }

    @DeleteMapping("/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReminder(@RequestParam Long id,
                               @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authService.getCurrentUserId(jwt);
        reminderService.deleteReminder(id, userId);
    }

    @PutMapping("/edit/{id}")
    public Reminder editReminder(@PathVariable Long id,
                                 @AuthenticationPrincipal Jwt jwt,
                                 @RequestBody Reminder updateReminder) {
        Integer userId = authService.getCurrentUserId(jwt);
        return reminderService.updateReminder(id, userId, updateReminder);
    }

    @GetMapping("/search")
    public List<Reminder> searchReminders(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime remind,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authService.getCurrentUserId(jwt);
        return reminderService.searchReminders(userId, title, description, remind);
    }

    @GetMapping("/filter")
    public ResponseEntity<Page<Reminder>> filterReminders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal Jwt jwt) {
        Integer userId = authService.getCurrentUserId(jwt);
        Pageable pageable = PageRequest.of(page, size, Sort.by("remind").ascending());

        Page<Reminder> reminders = reminderService.filterRemindersByUser(userId, start, end, pageable);
        return ResponseEntity.ok(reminders);
    }

    @PostMapping("/user/settings/telegram")
    public ResponseEntity<?> setTelegramUsername(@AuthenticationPrincipal Jwt jwt,
                                                 @RequestParam String telegramUsername) {

        Integer userId = authService.getCurrentUserId(jwt);

        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        userService.editTelegramUsername(user.getId(), telegramUsername);

        return ResponseEntity.ok(Map.of(
                "message", "Telegram username сохранен",
                "telegramUsername", telegramUsername
        ));
    }
}