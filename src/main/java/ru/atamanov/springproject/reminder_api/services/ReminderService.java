package ru.atamanov.springproject.reminder_api.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.atamanov.springproject.reminder_api.models.Reminder;
import ru.atamanov.springproject.reminder_api.database.repositories.ReminderRepository;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReminderService {

    private ReminderRepository reminderRepository;
    private final ReminderSchedulingService schedulingService;

    @Autowired
    public ReminderService(ReminderRepository reminderRepository, ReminderSchedulingService schedulingService) {
        this.reminderRepository = reminderRepository;
        this.schedulingService = schedulingService;
    }

    public Page<Reminder> findAllReminders(Pageable pageable) {
        return reminderRepository.findAll(pageable);
    }

    public Page<Reminder> findRemindersByUserId(Integer userId, Pageable pageable) {
        return reminderRepository.findRemindersByUserId(userId, pageable);
    }

    public List<Reminder> findRemindersByUserId(Integer userId) {
        return reminderRepository.findRemindersByUserId(userId);
    }

    public Reminder findReminderById(Long id){
        return reminderRepository.findById(id);
    }

    public Reminder createReminder(Reminder reminder){
        Reminder savedReminder = reminderRepository.save(reminder);
        schedulingService.scheduleReminderNotification(savedReminder);
        return savedReminder;
    }

    @Transactional
    public void deleteReminderById(Long id){
        reminderRepository.deleteReminderById(id);
    }


    public List<Reminder> searchReminders(Integer userId, String title, String description, LocalDateTime remind) {

        List<Reminder> userReminders = reminderRepository.findRemindersByUserId(userId);

        if ((title == null || title.trim().isEmpty()) &&
                (description == null || description.trim().isEmpty()) &&
                remind == null) {
            return userReminders;
        }

        return userReminders.stream()
                .filter(reminder ->
                        (title == null || title.trim().isEmpty() ||
                                reminder.getTitle().toLowerCase().contains(title.toLowerCase())) &&
                                (description == null || description.trim().isEmpty() ||
                                        reminder.getDescription().toLowerCase().contains(description.toLowerCase())) &&
                                (remind == null || reminder.getRemind().equals(remind)))
                .collect(Collectors.toList());
    }


    public List<Reminder> filterReminders(LocalDateTime dateFrom, LocalDateTime dateTo,
                                          Pageable pageable) {
        List<Reminder> reminders;

        if (dateFrom != null && dateTo != null) {
            reminders = reminderRepository.findByRemindBetween(dateFrom, dateTo);
        } else if (dateFrom != null) {
            reminders = reminderRepository.findByRemindAfter(dateFrom);
        } else if (dateTo != null) {
            reminders = reminderRepository.findByRemindBefore(dateTo);
        } else {
            reminders = reminderRepository.findAll();
        }
        return reminders;
    }

    public Optional<Reminder> findByIdAndUserId(Long id, Integer userId) {
        return reminderRepository.findByIdAndUserId(id, userId);
    }

    public Reminder updateReminder(Reminder reminder){
        reminderRepository.save(reminder);
        return reminder;
    }

    public Page<Reminder> filterRemindersByUser(Integer userId, LocalDateTime start, LocalDateTime end, Pageable pageable) {
        if (start != null && end != null) {
            return reminderRepository.findByUserIdAndRemindBetween(userId, start, end, pageable);
        } else if (start != null) {
            return reminderRepository.findByUserIdAndRemindAfter(userId, start, pageable);
        } else if (end != null) {
            return reminderRepository.findByUserIdAndRemindBefore(userId, end, pageable);
        } else {
            return reminderRepository.findByUserId(userId, pageable);
        }
    }
}
