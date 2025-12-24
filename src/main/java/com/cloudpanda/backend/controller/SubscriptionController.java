package com.cloudpanda.backend.controller;

import com.cloudpanda.backend.model.Subscription;
import com.cloudpanda.backend.model.User;
import com.cloudpanda.backend.repository.SubscriptionRepository;
import com.cloudpanda.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {

    @Autowired
    SubscriptionRepository subscriptionRepository;

    @Autowired
    UserRepository userRepository;

    @PostMapping("/subscribe")
    public ResponseEntity<?> subscribe(@RequestBody SubscriptionRequest request) {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        User user = userRepository.findByUsername(userDetails.getUsername()).get();

        // End active subscription if any
        subscriptionRepository.findByUserIdAndIsActiveTrue(user.getId()).ifPresent(sub -> {
            sub.setActive(false);
            subscriptionRepository.save(sub);
        });

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setType(request.getType());
        subscription.setStartDate(LocalDate.now());

        if (request.getType() == Subscription.SubscriptionType.WEEKLY) {
            subscription.setEndDate(LocalDate.now().plusWeeks(1));
        } else {
            subscription.setEndDate(LocalDate.now().plusMonths(1));
        }

        subscription.setActive(true);
        subscriptionRepository.save(subscription);

        return ResponseEntity.ok("Subscription successful!");
    }

    // DTO for request
    public static class SubscriptionRequest {
        public Subscription.SubscriptionType type;

        public Subscription.SubscriptionType getType() {
            return type;
        }

        public void setType(Subscription.SubscriptionType type) {
            this.type = type;
        }
    }
}
