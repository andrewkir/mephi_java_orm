package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.Enrollment;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);
    boolean existsByStudentId(Long studentId);
    List<Enrollment> findAllByCourseIdOrderById(Long courseId);
    List<Enrollment> findAllByStudentIdOrderById(Long studentId);
}
