package com.cloudpanda.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "restaurants")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    @Enumerated(EnumType.STRING)
    private RestaurantType type;
    
    private String description;
    private String imageUrl;
    
    // For Cloud Kitchen logic
    private boolean isWeekendActive;
    
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    public enum RestaurantType {
        CLOUD_KITCHEN, DINE_IN, GROCERY
    }
}
