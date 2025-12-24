package com.cloudpanda.backend.controller;

import com.cloudpanda.backend.model.Restaurant;
import com.cloudpanda.backend.model.User;
import com.cloudpanda.backend.repository.RestaurantRepository;
import com.cloudpanda.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @Autowired
    RestaurantRepository restaurantRepository;
    
    @Autowired
    UserRepository userRepository;

    @GetMapping
    public List<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }
    
    @GetMapping("/type/{type}")
    public List<Restaurant> getRestaurantsByType(@PathVariable Restaurant.RestaurantType type) {
        return restaurantRepository.findByType(type);
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER') or hasRole('ADMIN')")
    public ResponseEntity<?> addRestaurant(@RequestBody Restaurant restaurant) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User owner = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        
        restaurant.setOwner(owner);
        Restaurant saved = restaurantRepository.save(restaurant);
        return ResponseEntity.ok(saved);
    }
}
