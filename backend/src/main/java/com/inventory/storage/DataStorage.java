package com.inventory.storage;

import com.inventory.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class DataStorage {
    public static final ConcurrentHashMap<Long, Store> STORES = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<Long, Product> PRODUCTS = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<Long, StoreInventory> STORE_INVENTORIES = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<Long, WarehouseInventory> WAREHOUSE_INVENTORIES = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<Long, SaleRecord> SALE_RECORDS = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<Long, ReplenishmentRequest> REPLENISHMENT_REQUESTS = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<Long, InTransitInventory> IN_TRANSIT_INVENTORIES = new ConcurrentHashMap<>();
    public static final ConcurrentHashMap<Long, StockAlert> STOCK_ALERTS = new ConcurrentHashMap<>();

    public static final AtomicLong STORE_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong PRODUCT_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong STORE_INVENTORY_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong WAREHOUSE_INVENTORY_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong SALE_RECORD_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong REQUEST_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong IN_TRANSIT_ID_GENERATOR = new AtomicLong(1);
    public static final AtomicLong ALERT_ID_GENERATOR = new AtomicLong(1);

    public static List<StoreInventory> getStoreInventoryByStoreId(Long storeId) {
        List<StoreInventory> result = new ArrayList<>();
        for (StoreInventory inventory : STORE_INVENTORIES.values()) {
            if (storeId.equals(inventory.getStoreId())) {
                result.add(inventory);
            }
        }
        return result;
    }

    public static StoreInventory getStoreInventory(Long storeId, Long productId) {
        for (StoreInventory inventory : STORE_INVENTORIES.values()) {
            if (storeId.equals(inventory.getStoreId()) && productId.equals(inventory.getProductId())) {
                return inventory;
            }
        }
        return null;
    }

    public static WarehouseInventory getWarehouseInventory(Long productId) {
        for (WarehouseInventory inventory : WAREHOUSE_INVENTORIES.values()) {
            if (productId.equals(inventory.getProductId())) {
                return inventory;
            }
        }
        return null;
    }

    public static List<ReplenishmentRequest> getRequestsByStoreId(Long storeId) {
        List<ReplenishmentRequest> result = new ArrayList<>();
        for (ReplenishmentRequest request : REPLENISHMENT_REQUESTS.values()) {
            if (storeId.equals(request.getStoreId())) {
                result.add(request);
            }
        }
        return result;
    }

    public static List<SaleRecord> getSalesByStoreId(Long storeId) {
        List<SaleRecord> result = new ArrayList<>();
        for (SaleRecord record : SALE_RECORDS.values()) {
            if (storeId.equals(record.getStoreId())) {
                result.add(record);
            }
        }
        return result;
    }

    public static List<InTransitInventory> getInTransitByStoreId(Long storeId) {
        List<InTransitInventory> result = new ArrayList<>();
        for (InTransitInventory inTransit : IN_TRANSIT_INVENTORIES.values()) {
            if (storeId.equals(inTransit.getStoreId()) && 
                ("SHIPPED".equals(inTransit.getStatus()) || "OVERDUE".equals(inTransit.getStatus()))) {
                result.add(inTransit);
            }
        }
        return result;
    }
}
