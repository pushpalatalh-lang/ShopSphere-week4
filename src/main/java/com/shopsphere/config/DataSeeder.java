package com.shopsphere.config;

import com.shopsphere.model.Product;
import com.shopsphere.repository.ProductRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Adds a few sample products on startup so the dashboard is never empty. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final ProductRepository repo;

    public DataSeeder(ProductRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        repo.save(new Product("Wireless Headphones", "Noise-cancelling, 30h battery", new BigDecimal("2499.00"), 25));
        repo.save(new Product("Mechanical Keyboard", "Hot-swappable, RGB backlight", new BigDecimal("3999.00"), 12));
        repo.save(new Product("Running Shoes", "Lightweight daily trainers", new BigDecimal("1899.00"), 40));
        repo.save(new Product("Smart Water Bottle", "Tracks hydration, glows to remind you", new BigDecimal("899.00"), 4));
        repo.save(new Product("Backpack 30L", "Water-resistant, laptop sleeve", new BigDecimal("1299.00"), 18));
    }
}
