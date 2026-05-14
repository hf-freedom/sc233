package com.inventory.service;

import com.inventory.dto.AllocateRequestDto;
import com.inventory.dto.ReceiveRequestDto;
import com.inventory.dto.SaleRequest;
import com.inventory.dto.ReplenishmentRequestDto;
import com.inventory.entity.*;
import com.inventory.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    @Autowired
    private StoreService storeService;

    @Autowired
    private ProductService productService;

    public List<StoreInventory> getStoreInventory(Long storeId) {
        return DataStorage.getStoreInventoryByStoreId(storeId);
    }

    public StoreInventory updateSafetyStock(Long inventoryId, Integer safetyStock) {
        StoreInventory inventory = DataStorage.STORE_INVENTORIES.get(inventoryId);
        if (inventory != null) {
            inventory.setSafetyStock(safetyStock);
            inventory.setUpdateTime(LocalDateTime.now());
            checkAndCreateAlert(inventory);
            return inventory;
        }
        return null;
    }

    public SaleRecord recordSale(SaleRequest request) {
        StoreInventory inventory = DataStorage.getStoreInventory(request.getStoreId(), request.getProductId());
        if (inventory == null) {
            throw new RuntimeException("门店商品库存不存在");
        }
        if (inventory.getQuantity() < request.getQuantity()) {
            throw new RuntimeException("库存不足");
        }

        inventory.setQuantity(inventory.getQuantity() - request.getQuantity());
        inventory.setUpdateTime(LocalDateTime.now());

        Product product = productService.getProductById(request.getProductId());
        SaleRecord saleRecord = new SaleRecord();
        saleRecord.setId(DataStorage.SALE_RECORD_ID_GENERATOR.getAndIncrement());
        saleRecord.setStoreId(request.getStoreId());
        saleRecord.setProductId(request.getProductId());
        saleRecord.setProductName(product.getName());
        saleRecord.setQuantity(request.getQuantity());
        saleRecord.setPrice(product.getPrice());
        saleRecord.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
        saleRecord.setSaleTime(LocalDateTime.now());
        saleRecord.setCreateTime(LocalDateTime.now());
        DataStorage.SALE_RECORDS.put(saleRecord.getId(), saleRecord);

        checkAndCreateAlert(inventory);
        return saleRecord;
    }

    private void checkAndCreateAlert(StoreInventory inventory) {
        if (inventory.getQuantity() < inventory.getSafetyStock()) {
            boolean existingAlert = DataStorage.STOCK_ALERTS.values().stream()
                    .anyMatch(a -> a.getStoreId().equals(inventory.getStoreId())
                            && a.getProductId().equals(inventory.getProductId())
                            && "ACTIVE".equals(a.getStatus()));

            if (!existingAlert) {
                StockAlert alert = new StockAlert();
                alert.setId(DataStorage.ALERT_ID_GENERATOR.getAndIncrement());
                alert.setStoreId(inventory.getStoreId());
                alert.setStoreName(storeService.getStoreById(inventory.getStoreId()).getName());
                alert.setProductId(inventory.getProductId());
                alert.setProductName(inventory.getProductName());
                alert.setCurrentStock(inventory.getQuantity());
                alert.setSafetyStock(inventory.getSafetyStock());
                double ratio = (double) inventory.getQuantity() / inventory.getSafetyStock();
                alert.setLevel(ratio < 0.5 ? "HIGH" : ratio < 0.8 ? "MEDIUM" : "LOW");
                alert.setAlertTime(LocalDateTime.now());
                alert.setStatus("ACTIVE");
                DataStorage.STOCK_ALERTS.put(alert.getId(), alert);
            }
        }
    }

    public List<SaleRecord> getSaleRecords(Long storeId) {
        return DataStorage.getSalesByStoreId(storeId).stream()
                .sorted((a, b) -> b.getSaleTime().compareTo(a.getSaleTime()))
                .collect(Collectors.toList());
    }

    public ReplenishmentRequest createReplenishmentRequest(ReplenishmentRequestDto dto) {
        Store store = storeService.getStoreById(dto.getStoreId());
        Product product = productService.getProductById(dto.getProductId());

        ReplenishmentRequest request = new ReplenishmentRequest();
        request.setId(DataStorage.REQUEST_ID_GENERATOR.getAndIncrement());
        request.setRequestNo("RP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        request.setStoreId(dto.getStoreId());
        request.setStoreName(store.getName());
        request.setProductId(dto.getProductId());
        request.setProductName(product.getName());
        request.setRequestQuantity(dto.getQuantity());
        request.setAllocatedQuantity(0);
        request.setReceivedQuantity(0);
        request.setStatus("PENDING");
        request.setRequestTime(LocalDateTime.now());
        request.setRemark(dto.getRemark());
        DataStorage.REPLENISHMENT_REQUESTS.put(request.getId(), request);

        return request;
    }

    public List<ReplenishmentRequest> getReplenishmentRequests(Long storeId) {
        List<ReplenishmentRequest> requests = storeId != null
                ? DataStorage.getRequestsByStoreId(storeId)
                : new ArrayList<>(DataStorage.REPLENISHMENT_REQUESTS.values());
        return requests.stream()
                .sorted((a, b) -> b.getRequestTime().compareTo(a.getRequestTime()))
                .collect(Collectors.toList());
    }

    public ReplenishmentRequest allocateInventory(AllocateRequestDto dto) {
        ReplenishmentRequest request = DataStorage.REPLENISHMENT_REQUESTS.get(dto.getRequestId());
        if (request == null) {
            throw new RuntimeException("补货申请不存在");
        }
        if (!"PENDING".equals(request.getStatus()) && !"PARTIAL".equals(request.getStatus())) {
            throw new RuntimeException("当前状态无法分配");
        }

        WarehouseInventory warehouseInventory = DataStorage.getWarehouseInventory(request.getProductId());
        if (warehouseInventory == null || warehouseInventory.getQuantity() <= 0) {
            throw new RuntimeException("仓库库存不足");
        }

        int remainingToAllocate = request.getRequestQuantity() - request.getAllocatedQuantity();
        int maxCanAllocate = Math.min(remainingToAllocate, warehouseInventory.getQuantity());
        int actualAllocate = Math.min(dto.getQuantity(), maxCanAllocate);

        if (actualAllocate <= 0) {
            throw new RuntimeException("无可分配库存");
        }

        warehouseInventory.setQuantity(warehouseInventory.getQuantity() - actualAllocate);
        warehouseInventory.setUpdateTime(LocalDateTime.now());

        request.setAllocatedQuantity(request.getAllocatedQuantity() + actualAllocate);
        request.setAllocateTime(LocalDateTime.now());

        if (request.getAllocatedQuantity().equals(request.getRequestQuantity())) {
            request.setStatus("ALLOCATED");
        } else {
            request.setStatus("PARTIAL");
        }

        InTransitInventory inTransit = new InTransitInventory();
        inTransit.setId(DataStorage.IN_TRANSIT_ID_GENERATOR.getAndIncrement());
        inTransit.setRequestId(request.getId());
        inTransit.setRequestNo(request.getRequestNo());
        inTransit.setStoreId(request.getStoreId());
        inTransit.setStoreName(request.getStoreName());
        inTransit.setProductId(request.getProductId());
        inTransit.setProductName(request.getProductName());
        inTransit.setQuantity(actualAllocate);
        inTransit.setShipTime(LocalDateTime.now());
        inTransit.setStatus("SHIPPED");
        DataStorage.IN_TRANSIT_INVENTORIES.put(inTransit.getId(), inTransit);

        return request;
    }

    public List<InTransitInventory> getInTransitInventory(Long storeId) {
        return storeId != null
                ? DataStorage.getInTransitByStoreId(storeId)
                : new ArrayList<>(DataStorage.IN_TRANSIT_INVENTORIES.values());
    }

    public InTransitInventory receiveInventory(ReceiveRequestDto dto) {
        InTransitInventory inTransit = DataStorage.IN_TRANSIT_INVENTORIES.get(dto.getInTransitId());
        if (inTransit == null) {
            throw new RuntimeException("在途库存不存在");
        }
        if (!"SHIPPED".equals(inTransit.getStatus())) {
            throw new RuntimeException("当前状态无法收货");
        }

        StoreInventory storeInventory = DataStorage.getStoreInventory(inTransit.getStoreId(), inTransit.getProductId());
        if (storeInventory == null) {
            throw new RuntimeException("门店商品库存不存在");
        }

        storeInventory.setQuantity(storeInventory.getQuantity() + dto.getQuantity());
        storeInventory.setUpdateTime(LocalDateTime.now());

        inTransit.setReceiveTime(LocalDateTime.now());
        inTransit.setStatus("RECEIVED");

        ReplenishmentRequest request = DataStorage.REPLENISHMENT_REQUESTS.get(inTransit.getRequestId());
        if (request != null) {
            request.setReceivedQuantity(request.getReceivedQuantity() + dto.getQuantity());
            if (request.getReceivedQuantity().equals(request.getRequestQuantity())) {
                request.setStatus("COMPLETED");
                request.setReceiveTime(LocalDateTime.now());
            } else if (request.getReceivedQuantity() > 0) {
                request.setStatus("PARTIAL_RECEIVED");
            }
        }

        resolveAlert(inTransit.getStoreId(), inTransit.getProductId());

        return inTransit;
    }

    private void resolveAlert(Long storeId, Long productId) {
        StoreInventory inventory = DataStorage.getStoreInventory(storeId, productId);
        if (inventory != null && inventory.getQuantity() >= inventory.getSafetyStock()) {
            for (StockAlert alert : DataStorage.STOCK_ALERTS.values()) {
                if (alert.getStoreId().equals(storeId)
                        && alert.getProductId().equals(productId)
                        && "ACTIVE".equals(alert.getStatus())) {
                    alert.setStatus("RESOLVED");
                }
            }
        }
    }

    public List<StockAlert> getStockAlerts(String status) {
        return DataStorage.STOCK_ALERTS.values().stream()
                .filter(alert -> status == null || status.equals(alert.getStatus()))
                .sorted((a, b) -> b.getAlertTime().compareTo(a.getAlertTime()))
                .collect(Collectors.toList());
    }

    public List<ReplenishmentStatistics> getStatistics() {
        List<ReplenishmentStatistics> statistics = new ArrayList<>();

        for (Store store : DataStorage.STORES.values()) {
            for (Product product : DataStorage.PRODUCTS.values()) {
                ReplenishmentStatistics stat = new ReplenishmentStatistics();
                stat.setStoreId(store.getId());
                stat.setStoreName(store.getName());
                stat.setProductId(product.getId());
                stat.setProductName(product.getName());

                int totalSales = DataStorage.SALE_RECORDS.values().stream()
                        .filter(s -> s.getStoreId().equals(store.getId()) && s.getProductId().equals(product.getId()))
                        .mapToInt(SaleRecord::getQuantity)
                        .sum();
                stat.setTotalSales(totalSales);

                int totalReplenishment = DataStorage.REPLENISHMENT_REQUESTS.values().stream()
                        .filter(r -> r.getStoreId().equals(store.getId()) && r.getProductId().equals(product.getId()))
                        .mapToInt(ReplenishmentRequest::getReceivedQuantity)
                        .sum();
                stat.setTotalReplenishment(totalReplenishment);

                int outOfStockCount = (int) DataStorage.STOCK_ALERTS.values().stream()
                        .filter(a -> a.getStoreId().equals(store.getId()) && a.getProductId().equals(product.getId()))
                        .count();
                stat.setOutOfStockCount(outOfStockCount);

                List<ReplenishmentRequest> completedRequests = DataStorage.REPLENISHMENT_REQUESTS.values().stream()
                        .filter(r -> r.getStoreId().equals(store.getId())
                                && r.getProductId().equals(product.getId())
                                && "COMPLETED".equals(r.getStatus()))
                        .collect(Collectors.toList());

                if (!completedRequests.isEmpty()) {
                    double avgCycle = completedRequests.stream()
                            .filter(r -> r.getRequestTime() != null && r.getReceiveTime() != null)
                            .mapToLong(r -> ChronoUnit.HOURS.between(r.getRequestTime(), r.getReceiveTime()))
                            .average()
                            .orElse(0);
                    stat.setAvgReplenishmentCycle(avgCycle);
                } else {
                    stat.setAvgReplenishmentCycle(0.0);
                }

                StoreInventory inventory = DataStorage.getStoreInventory(store.getId(), product.getId());
                if (inventory != null && inventory.getQuantity() > 0) {
                    stat.setTurnoverRate((double) totalSales / inventory.getQuantity());
                } else {
                    stat.setTurnoverRate(0.0);
                }

                statistics.add(stat);
            }
        }

        return statistics;
    }

    public List<ReplenishmentRequest> generateAutoSuggestions(Long storeId) {
        List<ReplenishmentRequest> suggestions = new ArrayList<>();
        List<StoreInventory> inventories = storeId != null
                ? DataStorage.getStoreInventoryByStoreId(storeId)
                : new ArrayList<>(DataStorage.STORE_INVENTORIES.values());

        for (StoreInventory inventory : inventories) {
            if (inventory.getQuantity() < inventory.getSafetyStock()) {
                int suggestQty = inventory.getSafetyStock() * 2 - inventory.getQuantity();

                ReplenishmentRequest suggestion = new ReplenishmentRequest();
                suggestion.setStoreId(inventory.getStoreId());
                suggestion.setStoreName(storeService.getStoreById(inventory.getStoreId()).getName());
                suggestion.setProductId(inventory.getProductId());
                suggestion.setProductName(inventory.getProductName());
                suggestion.setRequestQuantity(suggestQty);
                suggestion.setStatus("SUGGESTION");
                suggestion.setRequestTime(LocalDateTime.now());
                suggestions.add(suggestion);
            }
        }

        return suggestions;
    }

    public List<WarehouseInventory> getWarehouseInventory() {
        return new ArrayList<>(DataStorage.WAREHOUSE_INVENTORIES.values());
    }
}
