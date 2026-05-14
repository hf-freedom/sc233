package com.inventory.controller;

import com.inventory.common.Result;
import com.inventory.dto.*;
import com.inventory.entity.*;
import com.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/store/{storeId}")
    public Result<List<StoreInventory>> getStoreInventory(@PathVariable Long storeId) {
        return Result.success(inventoryService.getStoreInventory(storeId));
    }

    @PutMapping("/safety-stock/{inventoryId}")
    public Result<StoreInventory> updateSafetyStock(@PathVariable Long inventoryId, @RequestParam Integer safetyStock) {
        return Result.success(inventoryService.updateSafetyStock(inventoryId, safetyStock));
    }

    @PostMapping("/sale")
    public Result<SaleRecord> recordSale(@RequestBody SaleRequest request) {
        try {
            return Result.success(inventoryService.recordSale(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/sales/{storeId}")
    public Result<List<SaleRecord>> getSaleRecords(@PathVariable Long storeId) {
        return Result.success(inventoryService.getSaleRecords(storeId));
    }

    @PostMapping("/replenishment")
    public Result<ReplenishmentRequest> createReplenishmentRequest(@RequestBody ReplenishmentRequestDto dto) {
        return Result.success(inventoryService.createReplenishmentRequest(dto));
    }

    @GetMapping("/replenishment")
    public Result<List<ReplenishmentRequest>> getReplenishmentRequests(@RequestParam(required = false) Long storeId) {
        return Result.success(inventoryService.getReplenishmentRequests(storeId));
    }

    @PostMapping("/allocate")
    public Result<ReplenishmentRequest> allocateInventory(@RequestBody AllocateRequestDto dto) {
        try {
            return Result.success(inventoryService.allocateInventory(dto));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/in-transit")
    public Result<List<InTransitInventory>> getInTransitInventory(@RequestParam(required = false) Long storeId) {
        return Result.success(inventoryService.getInTransitInventory(storeId));
    }

    @PostMapping("/receive")
    public Result<InTransitInventory> receiveInventory(@RequestBody ReceiveRequestDto dto) {
        try {
            return Result.success(inventoryService.receiveInventory(dto));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/alerts")
    public Result<List<StockAlert>> getStockAlerts(@RequestParam(required = false) String status) {
        return Result.success(inventoryService.getStockAlerts(status));
    }

    @GetMapping("/statistics")
    public Result<List<ReplenishmentStatistics>> getStatistics() {
        return Result.success(inventoryService.getStatistics());
    }

    @GetMapping("/suggestions")
    public Result<List<ReplenishmentRequest>> getAutoSuggestions(@RequestParam(required = false) Long storeId) {
        return Result.success(inventoryService.generateAutoSuggestions(storeId));
    }

    @GetMapping("/warehouse")
    public Result<List<WarehouseInventory>> getWarehouseInventory() {
        return Result.success(inventoryService.getWarehouseInventory());
    }
}
