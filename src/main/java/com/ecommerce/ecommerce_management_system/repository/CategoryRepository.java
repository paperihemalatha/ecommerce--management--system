package com.ecommerce.ecommerce_management_system.repository;


import com.ecommerce.ecommerce_management_system.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

    public interface CategoryRepository extends JpaRepository<Category, Long> {
    }

