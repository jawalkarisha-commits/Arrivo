package com.arrivo.service;

import com.arrivo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private final JavaMailSender mailSender;
    private final UserRepository userRepository;
    private final boolean enabled;
    private final String from;

    public EmailNotificationService(
            JavaMailSender mailSender,
            UserRepository userRepository,
            @Value("${app.notifications.email.enabled:false}") boolean enabled,
            @Value("${spring.mail.username:noreply@arrivo.local}") String from) {
        this.mailSender = mailSender;
        this.userRepository = userRepository;
        this.enabled = enabled;
        this.from = from;
    }

    public void sendToUser(Long userId, String subject, String message) {
        if (!enabled) {
            return;
        }

        userRepository.findById(userId).ifPresent(user -> {
            if (user.getEmail() != null && !user.getEmail().isBlank()) {
                SimpleMailMessage mail = new SimpleMailMessage();
                mail.setFrom(from);
                mail.setTo(user.getEmail());
                mail.setSubject(subject);
                mail.setText(message);
                mailSender.send(mail);
            }
        });
    }
}
