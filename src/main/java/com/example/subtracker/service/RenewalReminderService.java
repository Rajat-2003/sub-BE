package com.example.subtracker.service;

import com.example.subtracker.model.Subscription;
import com.example.subtracker.model.User;
import com.example.subtracker.repository.SubscriptionRepository;
import com.example.subtracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RenewalReminderService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Value("${subtracker.email.notification-days:3}")
    private int notificationDays;

    // Run every day at 9:00 AM
    @Scheduled(cron = "0 0 9 * * ?")
    public void checkForUpcomingRenewals() {
        LocalDate reminderDate = LocalDate.now().plusDays(notificationDays);

        // Get all users with active subscriptions
        List<User> users = userRepository.findAll();

        for (User user : users) {
            // Get subscriptions due on the reminder date for this user
            List<Subscription> upcomingSubscriptions = subscriptionRepository
                    .findByUserAndNextDueDateBetween(
                            user,
                            LocalDate.now().plusDays(1), // Start from tomorrow
                            reminderDate
                    );

            if (!upcomingSubscriptions.isEmpty()) {
                try {
                    emailService.sendRenewalReminder(user, upcomingSubscriptions);
                    System.out.println("Sent renewal reminder to: " + user.getEmail());
                } catch (Exception e) {
                    System.err.println("Failed to send email to: " + user.getEmail());
                    e.printStackTrace();
                }
            }
        }
    }

    // Additional method to get upcoming renewals for a specific user
    public List<Subscription> getUpcomingRenewalsForUser(User user, int days) {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(days);
        return subscriptionRepository.findByUserAndNextDueDateBetween(user, startDate, endDate);
    }
}