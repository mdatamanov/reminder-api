package ru.atamanov.springproject.reminder_api.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import ru.atamanov.springproject.reminder_api.dto.EmailDto;
import ru.atamanov.springproject.reminder_api.dto.EmailMapper;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailMapper emailMapper;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Autowired
    public EmailService(JavaMailSender mailSender,  EmailMapper emailMapper) {
        this.mailSender = mailSender;
        this.emailMapper = emailMapper;
    }

    public void sendReminderEmail(String toEmail, String subject, String message) {
        try {
            EmailDto dto = new EmailDto();
            dto.setTo(toEmail);
            dto.setSubject(subject);
            dto.setText(message);

            SimpleMailMessage email = emailMapper.toMessage(dto, fromEmail);

            mailSender.send(email);

        } catch (Exception e) {
            throw new RuntimeException("Ошибка отправки email: " + e.getMessage());
        }
    }
}