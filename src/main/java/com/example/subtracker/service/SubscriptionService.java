package com.example.subtracker.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.subtracker.model.Subscription;
import com.example.subtracker.model.User;
import com.example.subtracker.repository.SubscriptionRepository;

@Service
public class SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    public List<com.example.subtracker.model.Subscription> getAllSubscriptionsForUser(User user) {
        return subscriptionRepository.findByUser(user);
    }

    public Optional<Subscription> getSubscriptionByIdForUser(Long id, User user) {
        // This ensures a user can only access their own subscriptions
        return subscriptionRepository.findById(id)
                .filter(subscription -> subscription.getUser().getId().equals(user.getId()));
    }

    public Subscription createSubscription(Subscription subscription, User user) {
        subscription.setUser(user);
        return subscriptionRepository.save(subscription);
    }

    public Optional<Subscription> updateSubscription(Long id, Subscription subscriptionDetails, User user) {
        return getSubscriptionByIdForUser(id, user)
                .map(subscription -> {
                    subscription.setName(subscriptionDetails.getName());
                    subscription.setPrice(subscriptionDetails.getPrice());
                    subscription.setBillingCycle(subscriptionDetails.getBillingCycle());
                    subscription.setNextDueDate(subscriptionDetails.getNextDueDate());
                    subscription.setCategory(subscriptionDetails.getCategory());
                    subscription.setNotes(subscriptionDetails.getNotes());
                    return subscriptionRepository.save(subscription);
                });
    }

    public boolean deleteSubscription(Long id, User user) {
        Optional<Subscription> subscription = getSubscriptionByIdForUser(id, user);
        if (subscription.isPresent()) {
            subscriptionRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Double getTotalMonthlyCostForUser(User user) {
        List<Subscription> userSubs = getAllSubscriptionsForUser(user);
        return userSubs.stream()
                .mapToDouble(sub -> {
                    // Simple conversion logic. A real app would have more complex logic.
                    switch (sub.getBillingCycle()) {
                        case MONTHLY:
                            return sub.getPrice();
                        case QUARTERLY:
                            return sub.getPrice() / 3;
                        case BIANNUAL:
                            return sub.getPrice() / 6;
                        case ANNUAL:
                            return sub.getPrice() / 12;
                        default:
                            return 0.0;
                    }
                })
                .sum();
    }

    public List<Subscription> getUpcomingRenewalsForUser(User user, int days) {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(days);
        return subscriptionRepository.findByUserAndNextDueDateBetween(user, start, end);
    }
}