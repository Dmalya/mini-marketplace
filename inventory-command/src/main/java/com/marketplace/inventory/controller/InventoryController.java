package com.marketplace.inventory.controller;

import com.marketplace.inventory.dto.CreateInventoryRequest;
import com.marketplace.inventory.dto.InventoryResponse;
import com.marketplace.inventory.dto.UpdateInventoryRequest;
import com.marketplace.inventory.exception.ResourceNotFoundException;
import com.marketplace.inventory.mapper.InventoryMapper;
import com.marketplace.inventory.model.InventoryItem;
import com.marketplace.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse create(@RequestBody CreateInventoryRequest request) {
        log.info("Creating inventory item {}", request);
        return InventoryMapper.toResponse(
                inventoryService.createItem(request)
        );
    }

    @PutMapping("/{id}")
    public InventoryResponse updateItem(
            @PathVariable UUID id,
            @RequestBody UpdateInventoryRequest request
    ) {
//        InventoryItem existing = inventoryService.getItem(id)
//                .orElseThrow(() -> new ResourceNotFoundException(
//                        "Inventory item not found: " + id ));

        return InventoryMapper.toResponse(
                inventoryService.updateItem(id, request)
        );
    }

    @GetMapping("/{id}")
    public InventoryResponse getById(@PathVariable UUID id) {
        return inventoryService.getItem(id)
                .map(InventoryMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory item not found: " + id
                ));
    }

    @GetMapping
    public List<InventoryResponse> getAll() {
        return inventoryService.getAllItems()
                .stream()
                .map(InventoryMapper::toResponse)
                .toList();
    }

}
