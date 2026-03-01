package com.tutorial.tutorial.repository;

import java.util.List;

import com.tutorial.tutorial.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByNameContaining(String name);
    List<Product> findByInStock(boolean inStock);
}