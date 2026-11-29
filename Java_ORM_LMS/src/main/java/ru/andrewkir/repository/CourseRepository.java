package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
