package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.andrewkir.entity.Submission;

import java.util.List;
import java.util.Optional;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    @Query("select submission.assignment.id from Submission submission where submission.id = :id")
    Optional<Long> findAssignmentId(@Param("id") Long id);

    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    boolean existsByStudentId(Long studentId);
    boolean existsByAssignmentIdAndScoreGreaterThan(Long assignmentId, int score);
    List<Submission> findAllByAssignmentIdOrderById(Long assignmentId);
    List<Submission> findAllByStudentIdOrderById(Long studentId);
}
