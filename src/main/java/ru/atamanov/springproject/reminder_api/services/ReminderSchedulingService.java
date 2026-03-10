package ru.atamanov.springproject.reminder_api.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;
import ru.atamanov.springproject.reminder_api.database.repositories.ReminderRepository;
import ru.atamanov.springproject.reminder_api.models.Reminder;
import ru.atamanov.springproject.reminder_api.models.User;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class ReminderSchedulingService {

    private final TaskScheduler taskScheduler;
    private final EmailService emailService;
    private final ReminderRepository reminderRepository;
    private final TelegramNotificationService telegramService;

    @Autowired
    public ReminderSchedulingService(TaskScheduler taskScheduler, EmailService emailService, ReminderRepository reminderRepository, TelegramNotificationService telegramService) {
        this.taskScheduler = taskScheduler;
        this.emailService = emailService;
        this.reminderRepository = reminderRepository;
        this.telegramService = telegramService;
    }

    public void scheduleReminderNotification(Reminder reminder) {
        long delayMillis = calculateDelayMillis(reminder.getRemind());

        if (delayMillis <= 0) {
            sendNotificationImmediately(reminder);
            return;
        }

        Runnable reminderTask = () -> {
            sendNotification(reminder);
        };

        taskScheduler.schedule(reminderTask, Instant.now().plusMillis(delayMillis));
    }

    private long calculateDelayMillis(LocalDateTime reminderTime) {
        LocalDateTime now = LocalDateTime.now();

        if (reminderTime.isBefore(now)) {
            return 0;
        }

        Duration duration = Duration.between(now, reminderTime);
        return duration.toMillis();
    }

    private void sendNotification(Reminder reminder) {
        User user = reminder.getUser();

        String message = String.format(
                "📅 НАПОМИНАНИЕ\n\n📌 %s\n📝 %s\n⏰ %s",
                reminder.getTitle(),
                reminder.getDescription() != null ? reminder.getDescription() : "Без описания",
                reminder.getRemind().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
        );

        if (user.getTelegramUsername() != null && !user.getTelegramUsername().isEmpty()) {
            telegramService.sendToUsername(user.getTelegramUsername(), message);
        }
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            try {
                emailService.sendReminderEmail(user.getEmail(), "Напоминание: " + reminder.getTitle(), message);
            } catch (Exception ignored) {}
        }

        reminderRepository.delete(reminder);
    }


    private void sendNotificationImmediately(Reminder reminder) {
        taskScheduler.schedule(
                () -> sendNotification(reminder),
                Instant.now()
        );
    }
}