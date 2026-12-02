package com.shopsphere.service;

import com.shopsphere.dto.CreateProductRequest;
import com.shopsphere.dto.StockResponse;
import com.shopsphere.exception.ProductNotFoundException;
import com.shopsphere.model.Product;
import com.shopsphere.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product create(CreateProductRequest r) {
        return productRepository.save(new Product(r.name(), r.description(), r.price(), r.stock()));
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public StockResponse getStock(Long id) {
        Product p = getById(id);
        return new StockResponse(p.getId(), p.getName(), p.getStock());
    }
}
