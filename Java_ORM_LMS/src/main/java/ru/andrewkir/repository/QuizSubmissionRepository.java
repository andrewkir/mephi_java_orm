package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.QuizSubmission;

import java.util.List;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    boolean existsByStudentId(Long studentId);
    List<QuizSubmission> findAllByQuizIdOrderById(Long quizId);
    List<QuizSubmission> findAllByStudentIdOrderById(Long studentId);
    List<QuizSubmission> findAllByQuizModuleCourseIdOrderById(Long courseId);
}
