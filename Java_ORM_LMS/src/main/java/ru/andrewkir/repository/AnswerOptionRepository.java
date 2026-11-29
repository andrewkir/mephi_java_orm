package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.AnswerOption;


public interface AnswerOptionRepository extends JpaRepository<AnswerOption, Long> {
}
