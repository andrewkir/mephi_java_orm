package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.Lesson;


public interface LessonRepository extends JpaRepository<Lesson, Long> {
}
