package com.marketplace.inventory.repository;

import com.marketplace.inventory.model.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, UUID> {

    Optional<InventoryReservation> findByOrderIdAndItemId(UUID orderId, UUID itemId);

    boolean existsByOrderIdAndItemId(UUID orderId, UUID itemId);
}
