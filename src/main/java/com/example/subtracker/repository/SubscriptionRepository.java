package com.example.subtracker.repository;



import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.subtracker.model.Subscription;
import com.example.subtracker.model.User;


@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUser(User user);
    List<Subscription> findByUserAndNextDueDateBetween(User user, LocalDate startDate, LocalDate endDate);

    // Custom query to find subscriptions by user and category
    @Query("SELECT s FROM Subscription s WHERE s.user = :user AND s.category = :category")
    List<Subscription> findByUserAndCategory(@Param("user") User user, @Param("category") Subscription.Category category);


    
}
