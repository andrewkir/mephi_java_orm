package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.Tag;


public interface TagRepository extends JpaRepository<Tag, Long> {
}
