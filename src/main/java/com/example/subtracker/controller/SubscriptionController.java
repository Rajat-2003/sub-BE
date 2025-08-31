package com.example.subtracker.controller;

import com.example.subtracker.model.Subscription;
import com.example.subtracker.model.User;
import com.example.subtracker.security.services.UserDetailsImpl;
import com.example.subtracker.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;



@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    // Helper method to get the current user from authentication
    private User getCurrentUser(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        // Create a minimal user object with just the ID
        // In a real app, you might want to fetch the full user from database
        User user = new User();
        user.setId(userDetails.getId());
        return user;
    }

    @GetMapping
    public List<Subscription> getAllSubscriptionsForUser(Authentication authentication) {
        User user = getCurrentUser(authentication);
        return subscriptionService.getAllSubscriptionsForUser(user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Subscription> getSubscriptionById(@PathVariable Long id, Authentication authentication) {
        User user = getCurrentUser(authentication);
        Optional<Subscription> subscription = subscriptionService.getSubscriptionByIdForUser(id, user);
        return subscription.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Subscription createSubscription(@RequestBody Subscription subscription, Authentication authentication) {
        User user = getCurrentUser(authentication);
        return subscriptionService.createSubscription(subscription, user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Subscription> updateSubscription(@PathVariable Long id,
            @RequestBody Subscription subscriptionDetails,
            Authentication authentication) {
        User user = getCurrentUser(authentication);
        Optional<Subscription> updatedSubscription = subscriptionService.updateSubscription(id, subscriptionDetails,
                user);
        return updatedSubscription.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSubscription(@PathVariable Long id, Authentication authentication) {
        User user = getCurrentUser(authentication);
        boolean isDeleted = subscriptionService.deleteSubscription(id, user);
        if (isDeleted) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}