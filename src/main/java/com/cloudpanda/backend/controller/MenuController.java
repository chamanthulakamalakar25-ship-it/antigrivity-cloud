package com.cloudpanda.backend.controller;

import com.cloudpanda.backend.model.MenuItem;
import com.cloudpanda.backend.model.Restaurant;
import com.cloudpanda.backend.repository.MenuItemRepository;
import com.cloudpanda.backend.repository.RestaurantRepository;
import com.cloudpanda.backend.service.CloudKitchenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    MenuItemRepository menuItemRepository;
    
    @Autowired
    RestaurantRepository restaurantRepository;
    
    @Autowired
    CloudKitchenService cloudKitchenService;

    @GetMapping("/restaurant/{restaurantId}")
    public List<MenuItem> getMenuByRestaurant(@PathVariable Long restaurantId, 
                                              @RequestParam(required = false) boolean onlyAvailable) {
        List<MenuItem> items = menuItemRepository.findByRestaurantId(restaurantId);
        
        if (onlyAvailable) {
            return items.stream()
                    .filter(item -> cloudKitchenService.isItemAvailable(item))
                    .collect(Collectors.toList());
        }
        return items;
    }

    @PostMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasRole('OWNER') or hasRole('ADMIN')")
    public ResponseEntity<?> addMenuItem(@PathVariable Long restaurantId, @RequestBody MenuItem menuItem) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));
        
        menuItem.setRestaurant(restaurant);
        MenuItem saved = menuItemRepository.save(menuItem);
        return ResponseEntity.ok(saved);
    }
}
