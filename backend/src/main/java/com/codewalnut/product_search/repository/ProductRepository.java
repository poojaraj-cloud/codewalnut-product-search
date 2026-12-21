package com.codewalnut.product_search.repository;

import com.codewalnut.product_search.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository extends MongoRepository<Product, String> {
}
