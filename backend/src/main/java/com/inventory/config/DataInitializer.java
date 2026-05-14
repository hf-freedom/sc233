package com.inventory.config;

import com.inventory.entity.*;
import com.inventory.storage.DataStorage;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {
    @Override
    public void run(String... args) {
        initStores();
        initProducts();
        initWarehouseInventory();
        initStoreInventory();
    }

    private void initStores() {
        String[] storeNames = {"朝阳门店", "海淀门店", "西城门店", "东城门店", "丰台门店"};
        String[] addresses = {"北京市朝阳区建国路88号", "北京市海淀区中关村大街1号", "北京市西城区金融街18号", "北京市东城区王府井大街100号", "北京市丰台区南三环西路50号"};
        String[] managers = {"张三", "李四", "王五", "赵六", "钱七"};
        String[] phones = {"13800138001", "13800138002", "13800138003", "13800138004", "13800138005"};

        for (int i = 0; i < storeNames.length; i++) {
            Store store = new Store();
            store.setId(DataStorage.STORE_ID_GENERATOR.getAndIncrement());
            store.setName(storeNames[i]);
            store.setAddress(addresses[i]);
            store.setManager(managers[i]);
            store.setPhone(phones[i]);
            store.setCreateTime(LocalDateTime.now());
            store.setUpdateTime(LocalDateTime.now());
            DataStorage.STORES.put(store.getId(), store);
        }
    }

    private void initProducts() {
        String[][] productData = {
                {"可口可乐", "饮料", "瓶", "3.00"},
                {"农夫山泉", "饮料", "瓶", "2.00"},
                {"康师傅方便面", "食品", "袋", "5.00"},
                {"蒙牛纯牛奶", "乳品", "盒", "4.50"},
                {"乐事薯片", "零食", "袋", "8.00"},
                {"金龙鱼食用油", "粮油", "桶", "68.00"},
                {"海天酱油", "调味品", "瓶", "12.00"},
                {"维达纸巾", "日用品", "包", "15.00"}
        };

        for (String[] data : productData) {
            Product product = new Product();
            product.setId(DataStorage.PRODUCT_ID_GENERATOR.getAndIncrement());
            product.setName(data[0]);
            product.setCategory(data[1]);
            product.setUnit(data[2]);
            product.setPrice(new BigDecimal(data[3]));
            product.setCreateTime(LocalDateTime.now());
            product.setUpdateTime(LocalDateTime.now());
            DataStorage.PRODUCTS.put(product.getId(), product);
        }
    }

    private void initWarehouseInventory() {
        for (Product product : DataStorage.PRODUCTS.values()) {
            WarehouseInventory inventory = new WarehouseInventory();
            inventory.setId(DataStorage.WAREHOUSE_INVENTORY_ID_GENERATOR.getAndIncrement());
            inventory.setProductId(product.getId());
            inventory.setProductName(product.getName());
            inventory.setQuantity(500 + (int) (Math.random() * 500));
            inventory.setCreateTime(LocalDateTime.now());
            inventory.setUpdateTime(LocalDateTime.now());
            DataStorage.WAREHOUSE_INVENTORIES.put(inventory.getId(), inventory);
        }
    }

    private void initStoreInventory() {
        for (Store store : DataStorage.STORES.values()) {
            for (Product product : DataStorage.PRODUCTS.values()) {
                StoreInventory inventory = new StoreInventory();
                inventory.setId(DataStorage.STORE_INVENTORY_ID_GENERATOR.getAndIncrement());
                inventory.setStoreId(store.getId());
                inventory.setProductId(product.getId());
                inventory.setProductName(product.getName());
                inventory.setQuantity(50 + (int) (Math.random() * 50));
                inventory.setSafetyStock(30);
                inventory.setCreateTime(LocalDateTime.now());
                inventory.setUpdateTime(LocalDateTime.now());
                DataStorage.STORE_INVENTORIES.put(inventory.getId(), inventory);
            }
        }
    }
}
