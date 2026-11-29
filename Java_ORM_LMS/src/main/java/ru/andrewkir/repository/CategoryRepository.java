package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.Category;


public interface CategoryRepository extends JpaRepository<Category, Long> {
}
