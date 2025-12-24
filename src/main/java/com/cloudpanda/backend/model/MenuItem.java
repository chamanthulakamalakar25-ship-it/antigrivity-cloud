package com.cloudpanda.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalTime;

@Entity
@Table(name = "menu_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Double price;
    private String description;
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @Enumerated(EnumType.STRING)
    private Category category;

    // Time slot availability
    private LocalTime availableStartTime;
    private LocalTime availableEndTime;

    // Helper to check if item is currently available
    public boolean isAvailable() {
        LocalTime now = LocalTime.now();
        if (availableStartTime == null || availableEndTime == null) return true;
        return now.isAfter(availableStartTime) && now.isBefore(availableEndTime);
    }

    public enum Category {
        TIFFIN, LUNCH, SNACKS, DINNER, GROCERY_ITEM, DINE_IN_SPECIAL
    }
}
