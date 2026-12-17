package com.Ekart.Ekart.repository;
import com.Ekart.Ekart.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryId(Long categoryId);

    List<Product> findByAvailableTrue();

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByCategoryIdAndAvailableTrue(Long categoryId);
}
