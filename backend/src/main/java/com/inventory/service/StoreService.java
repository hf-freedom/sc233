package com.inventory.service;

import com.inventory.entity.Store;
import com.inventory.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class StoreService {
    public List<Store> getAllStores() {
        return new ArrayList<>(DataStorage.STORES.values());
    }

    public Store getStoreById(Long id) {
        return DataStorage.STORES.get(id);
    }

    public Store createStore(Store store) {
        store.setId(DataStorage.STORE_ID_GENERATOR.getAndIncrement());
        store.setCreateTime(LocalDateTime.now());
        store.setUpdateTime(LocalDateTime.now());
        DataStorage.STORES.put(store.getId(), store);
        return store;
    }

    public Store updateStore(Long id, Store store) {
        Store existing = DataStorage.STORES.get(id);
        if (existing != null) {
            existing.setName(store.getName());
            existing.setAddress(store.getAddress());
            existing.setManager(store.getManager());
            existing.setPhone(store.getPhone());
            existing.setUpdateTime(LocalDateTime.now());
            DataStorage.STORES.put(id, existing);
            return existing;
        }
        return null;
    }

    public boolean deleteStore(Long id) {
        return DataStorage.STORES.remove(id) != null;
    }
}
