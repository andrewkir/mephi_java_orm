package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.Quiz;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
}
