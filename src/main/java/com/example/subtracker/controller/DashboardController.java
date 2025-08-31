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
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private SubscriptionService subscriptionService;

    // Helper method to get the current user from authentication
    private User getCurrentUser(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = new User();
        user.setId(userDetails.getId());
        return user;
    }

    @GetMapping("/total-monthly-cost")
    public ResponseEntity<Double> getTotalMonthlyCost(Authentication authentication) {
        User user = getCurrentUser(authentication);
        Double total = subscriptionService.getTotalMonthlyCostForUser(user);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/upcoming-renewals")
    public ResponseEntity<List<Subscription>> getUpcomingRenewals(Authentication authentication,
            @RequestParam(defaultValue = "7") int days) {
        User user = getCurrentUser(authentication);
        List<Subscription> upcomingSubs = subscriptionService.getUpcomingRenewalsForUser(user, days);
        return ResponseEntity.ok(upcomingSubs);
    }
}