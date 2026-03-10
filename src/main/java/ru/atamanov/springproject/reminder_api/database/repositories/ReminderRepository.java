package ru.atamanov.springproject.reminder_api.database.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.atamanov.springproject.reminder_api.models.Reminder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder,Integer> {

    Reminder findById(Long id);

    void deleteReminderById(Long id);

    List<Reminder> findByRemindBetween(LocalDateTime start, LocalDateTime end);

    List<Reminder> findByRemindAfter(LocalDateTime date);

    List<Reminder> findByRemindBefore(LocalDateTime date);

    Page<Reminder> findRemindersByUserId(Integer userId, Pageable pageable);

    List<Reminder> findRemindersByUserId(Integer userId);

    Optional<Reminder> findByIdAndUserId(Long id, Integer userId);

    Page<Reminder> findByUserIdAndRemindBetween(Integer userId, LocalDateTime start, LocalDateTime end, Pageable pageable);

    Page<Reminder> findByUserIdAndRemindAfter(Integer userId, LocalDateTime start, Pageable pageable);

    Page<Reminder> findByUserIdAndRemindBefore(Integer userId, LocalDateTime end, Pageable pageable);

    Page<Reminder> findByUserId(Integer userId, Pageable pageable);
}
