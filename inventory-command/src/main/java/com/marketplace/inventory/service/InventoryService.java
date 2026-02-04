package com.marketplace.inventory.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marketplace.inventory.command.ReserveInventoryCommand;
import com.marketplace.inventory.dto.CreateInventoryRequest;
import com.marketplace.inventory.dto.UpdateInventoryRequest;
import com.marketplace.inventory.event.InventoryActionEvent;
import com.marketplace.inventory.event.InventoryCRUDEvent;
import com.marketplace.inventory.exception.ResourceNotFoundException;
import com.marketplace.inventory.model.InventoryItem;
import com.marketplace.inventory.outbox.OutboxEvent;
import com.marketplace.inventory.outbox.OutboxEventRepository;
import com.marketplace.inventory.repository.InventoryRepository;
import com.marketplace.inventory.repository.InventoryReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.marketplace.inventory.model.InventoryReservation;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;


import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class InventoryService {

    private final InventoryRepository repository;
    private final InventoryReservationRepository reservationRepo;
    private final ObjectMapper objectMapper;
    private final OutboxEventRepository outboxRepository;


    @Transactional
    public InventoryItem createItem(CreateInventoryRequest request) {
        if (repository.existsByName(request.name())) {
            throw new IllegalArgumentException(
                    "Item with name already exists: " + request.name()
            );
        }

        InventoryItem item = new InventoryItem();
        item.setName(request.name());
        item.setTotalQuantity(request.totalQuantity());
        item.setReservedQuantity(0);
        item.setPrice(request.price());

        log.info("Creating inventory item {}", item.getName());

        InventoryItem saved = repository.save(item);

        InventoryCRUDEvent event = new InventoryCRUDEvent(
                saved.getId(),
                Instant.now(),
                saved.getName(),
                "CREATED",
                saved.getTotalQuantity(),
                saved.getPrice()
        );

        saveOutboxCRUDEvent(event);

        return saved;
    }

    @Transactional
    public InventoryItem updateItem(UUID id,
                                    UpdateInventoryRequest request) {

        InventoryItem item = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Inventory item not found: " + id)
                );
        item.setTotalQuantity(request.totalQuantity());
        item.setPrice(request.price());

        log.info("Updating inventory item {}", item.getId());
        InventoryItem saved = repository.save(item);
        log.info("Inventory updated. id={}, qty={}",
                saved.getId(), saved.getTotalQuantity());

        InventoryCRUDEvent event = new InventoryCRUDEvent(
                saved.getId(),
                Instant.now(),
                saved.getName(),
                "UPDATED",
                saved.getTotalQuantity(),
                saved.getPrice()
        );

        saveOutboxCRUDEvent(event);


        return saved;
    }

    public Optional<InventoryItem> getItem(UUID id) {
        return repository.findById(id);
    }

    public List<InventoryItem> getAllItems() {
        return repository.findAll();
    }


    public void deleteItem(UUID id) {
        repository.deleteById(id);
    }


    private void saveOutboxCRUDEvent(InventoryCRUDEvent event) {
        try {
            outboxRepository.save(
                    new OutboxEvent(
                            "INVENTORY",
                            event.itemId(),
                            event.eventType(),
                            objectMapper.writeValueAsString(event)
                    )
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize inventory event", e);
        }
    }

    private void saveOutboxActionEvent(InventoryActionEvent event) {
        try {
            outboxRepository.save(
                    new OutboxEvent(
                            "INVENTORY",
                            event.itemId(),
                            event.eventType(),
                            objectMapper.writeValueAsString(event)
                    )
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize inventory event", e);
        }
    }


    @Transactional
    public void reserveInventory(ReserveInventoryCommand cmd) {

        // Idempotency check
        if (reservationRepo.existsByOrderIdAndItemId(cmd.orderId(), cmd.itemId())) {
            // Already reserved, do nothing
            return;
        }

        // Fetch the inventory item
        InventoryItem item = repository.findById(cmd.itemId())
                .orElseThrow(() -> new IllegalStateException("Inventory item not found: " + cmd.itemId()));

        // Check available stock
        if (!item.canReserve(cmd.quantity())) {
            throw new IllegalStateException("Insufficient stock for item: " + cmd.itemId());
        }

        // Reserve stock
        item.reserve(cmd.quantity());
        repository.save(item);

        // Save reservation
        InventoryReservation reservation = new InventoryReservation(
                UUID.randomUUID(),
                cmd.orderId(),
                cmd.itemId(),
                cmd.quantity(),
                InventoryReservation.Status.RESERVED
        );
        reservationRepo.save(reservation);

        // Create event
        InventoryActionEvent event = new InventoryActionEvent(
                item.getId(),
                Instant.now(),
                "RESERVED",
                cmd.quantity()
        );

        // Save outbox event
        saveOutboxActionEvent(event);
    }


    @Transactional
    public void releaseInventory(UUID orderId, UUID itemId) {

        InventoryReservation reservation =
                reservationRepo.findByOrderIdAndItemId(orderId, itemId)
                        .orElseThrow(() -> new IllegalStateException("Reservation not found"));

        if (reservation.getStatus() == InventoryReservation.Status.RELEASED) return;

        InventoryItem item = repository.findById(itemId)
                .orElseThrow(() -> new IllegalStateException("Inventory item not found"));

        item.release(reservation.getQuantity());
        repository.save(item);

        reservation.setStatus(InventoryReservation.Status.RELEASED);
        reservationRepo.save(reservation);

        InventoryActionEvent event = new InventoryActionEvent(
                itemId,
                Instant.now(),
                "RELEASED",
                reservation.getQuantity()
        );

        saveOutboxActionEvent(event);
    }

}
