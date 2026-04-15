package com.BlockChainTraceability.service;

import com.BlockChainTraceability.model.Product;
import com.BlockChainTraceability.repo.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public List<Product> getProductsByManufacturer(String email) {
        return productRepository
                .findByManufacturer_UsernameOrderByCreatedAtDesc(email);
    }
}
