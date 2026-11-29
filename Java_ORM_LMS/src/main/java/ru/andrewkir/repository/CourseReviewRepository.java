package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.CourseReview;

import java.util.List;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);
    boolean existsByStudentId(Long studentId);
    List<CourseReview> findAllByCourseIdOrderById(Long courseId);
}
