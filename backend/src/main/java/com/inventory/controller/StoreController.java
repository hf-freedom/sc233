package com.inventory.controller;

import com.inventory.common.Result;
import com.inventory.entity.Store;
import com.inventory.service.StoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores")
@CrossOrigin
public class StoreController {

    @Autowired
    private StoreService storeService;

    @GetMapping
    public Result<List<Store>> getAllStores() {
        return Result.success(storeService.getAllStores());
    }

    @GetMapping("/{id}")
    public Result<Store> getStoreById(@PathVariable Long id) {
        return Result.success(storeService.getStoreById(id));
    }

    @PostMapping
    public Result<Store> createStore(@RequestBody Store store) {
        return Result.success(storeService.createStore(store));
    }

    @PutMapping("/{id}")
    public Result<Store> updateStore(@PathVariable Long id, @RequestBody Store store) {
        return Result.success(storeService.updateStore(id, store));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteStore(@PathVariable Long id) {
        return Result.success(storeService.deleteStore(id));
    }
}
