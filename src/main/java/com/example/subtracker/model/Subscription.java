package com.example.subtracker.model;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "subscriptions")
@Data
@NoArgsConstructor
public class Subscription {

    public enum BillingCycle {
        MONTHLY, QUARTERLY, ANNUAL, BIANNUAL
    }

    public enum Category {
        ENTERTAINMENT, PRODUCTIVITY, SOFTWARE, GAMING, UTILITY, OTHER
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BillingCycle billingCycle;

    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate nextDueDate;

    @Enumerated(EnumType.STRING)
    private Category category;

    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    // Constructor without id and user for easy creation
    public Subscription(String name, Double price, BillingCycle billingCycle, LocalDate nextDueDate,
            Category category) {
        this.name = name;
        this.price = price;
        this.billingCycle = billingCycle;
        this.nextDueDate = nextDueDate;
        this.category = category;
    }
}