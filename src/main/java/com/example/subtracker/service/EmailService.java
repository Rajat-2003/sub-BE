package com.example.subtracker.service;

import com.example.subtracker.model.Subscription;
import com.example.subtracker.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${subtracker.email.from}")
    private String fromEmail;

    @Value("${subtracker.email.subject}")
    private String emailSubject;

    @Async
    public void sendRenewalReminder(User user, List<Subscription> upcomingSubscriptions) {
        if (user.getEmail() == null || upcomingSubscriptions.isEmpty()) {
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(user.getEmail());
            helper.setFrom(fromEmail);
            helper.setSubject(emailSubject);

            // Prepare Thymeleaf context
            Context context = new Context();
            context.setVariable("user", user);
            context.setVariable("subscriptions", upcomingSubscriptions);
            context.setVariable("totalAmount", calculateTotal(upcomingSubscriptions));
            context.setVariable("formatter", DateTimeFormatter.ofPattern("MMM dd, yyyy"));

            // Process HTML template
            String htmlContent = templateEngine.process("renewal-reminder", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (MessagingException e) {
            System.err.println("Failed to send email to: " + user.getEmail());
            e.printStackTrace();
        }
    }

    private Double calculateTotal(List<Subscription> subscriptions) {
        return subscriptions.stream()
                .mapToDouble(Subscription::getPrice)
                .sum();
    }

    @Async
    public void sendWelcomeEmail(User user) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(user.getEmail());
            helper.setFrom(fromEmail);
            helper.setSubject("Welcome to SubTracker!");

            Context context = new Context();
            context.setVariable("user", user);

            String htmlContent = templateEngine.process("welcome-email", context);
            helper.setText(htmlContent, true);

            mailSender.send(message);

        } catch (MessagingException e) {
            System.err.println("Failed to send welcome email to: " + user.getEmail());
        }
    }
}