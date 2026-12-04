package com.dailycodework.dreamshops.repository;

import com.dailycodework.dreamshops.entity.Category;
import com.dailycodework.dreamshops.request.AddProductRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Category findByName(String name);

    boolean existsByName(String name);
}
