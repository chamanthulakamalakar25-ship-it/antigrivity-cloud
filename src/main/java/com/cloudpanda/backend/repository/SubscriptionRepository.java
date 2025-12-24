package com.cloudpanda.backend.repository;

import com.cloudpanda.backend.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUserId(Long userId);

    Optional<Subscription> findByUserIdAndIsActiveTrue(Long userId);
}
