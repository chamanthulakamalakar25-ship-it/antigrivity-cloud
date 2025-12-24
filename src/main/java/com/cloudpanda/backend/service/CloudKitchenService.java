package com.cloudpanda.backend.service;

import com.cloudpanda.backend.model.MenuItem;
import com.cloudpanda.backend.model.Restaurant;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class CloudKitchenService {

    public boolean isItemAvailable(MenuItem item) {
        // Basic check for time range defined in item
        if (!item.isAvailable()) return false;
        
        // Category specific logic
        return isCategoryAvailableNow(item.getCategory());
    }
    
    public boolean isCategoryAvailableNow(MenuItem.Category category) {
        LocalTime now = LocalTime.now();
        DayOfWeek today = LocalDate.now().getDayOfWeek();
        boolean isWeekend = (today == DayOfWeek.SATURDAY || today == DayOfWeek.SUNDAY);

        // "weekends Staurday and Sunday" - applies to what? 
        // User said: "weekends Staurday and Sunday". Maybe a category? 
        // Or "Tiffin, Lunch, Snacks, Dinner" are daily, but "Weekends" is another category?
        // Assuming "Weekends" is a restriction or a special category.
        
        switch (category) {
            case TIFFIN:
                // 6am to 12pm
                return now.isAfter(LocalTime.of(6, 0)) && now.isBefore(LocalTime.of(12, 0));
            case LUNCH:
                // 12pm to 6pm
                return now.isAfter(LocalTime.of(12, 0)) && now.isBefore(LocalTime.of(18, 0));
            case DINNER:
                // 4pm to 12am
                // 12am is 00:00 next day. 
                // Special handling for 4pm (16:00) to Midnight
                return now.isAfter(LocalTime.of(16, 0)) && now.isBefore(LocalTime.of(23, 59, 59));
            case SNACKS:
                // All slots (Assuming 6am to 12am based on other slots?)
                // User said "All the slots". Let's assume always available for now 
                // or match the widest range 6am - 12am.
                return true; 
            case GROCERY_ITEM:
                return true; // Always available
            default:
                return true;
        }
    }
}
