package com.example.expensetracker.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.expensetracker.entity.Category;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByName(String name);
}
