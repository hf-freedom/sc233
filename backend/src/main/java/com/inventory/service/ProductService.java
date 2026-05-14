package com.inventory.service;

import com.inventory.entity.Product;
import com.inventory.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {
    public List<Product> getAllProducts() {
        return new ArrayList<>(DataStorage.PRODUCTS.values());
    }

    public Product getProductById(Long id) {
        return DataStorage.PRODUCTS.get(id);
    }

    public Product createProduct(Product product) {
        product.setId(DataStorage.PRODUCT_ID_GENERATOR.getAndIncrement());
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        DataStorage.PRODUCTS.put(product.getId(), product);
        return product;
    }

    public Product updateProduct(Long id, Product product) {
        Product existing = DataStorage.PRODUCTS.get(id);
        if (existing != null) {
            existing.setName(product.getName());
            existing.setCategory(product.getCategory());
            existing.setUnit(product.getUnit());
            existing.setPrice(product.getPrice());
            existing.setUpdateTime(LocalDateTime.now());
            DataStorage.PRODUCTS.put(id, existing);
            return existing;
        }
        return null;
    }

    public boolean deleteProduct(Long id) {
        return DataStorage.PRODUCTS.remove(id) != null;
    }
}
