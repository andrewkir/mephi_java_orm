package ru.andrewkir.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.andrewkir.api.LearningDtos.GradeInput;
import ru.andrewkir.api.LearningDtos.SubmissionInput;
import ru.andrewkir.api.LearningDtos.SubmissionView;
import ru.andrewkir.entity.Submission;
import ru.andrewkir.repository.AssignmentRepository;
import ru.andrewkir.repository.SubmissionRepository;
import ru.andrewkir.repository.UserRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubmissionService {
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final UserRepository users;
    private final EnrollmentService enrollments;

    @Transactional
    public SubmissionView submit(Long assignmentId, SubmissionInput input) {
        var assignment = Lookup.require(assignments, assignmentId, "Assignment");
        Long courseId = assignment.getLesson().getModule().getCourse().getId();
        var student = enrollments.requireEnrolledStudent(courseId, input.studentId());
        if (submissions.existsByAssignmentIdAndStudentId(assignmentId, student.getId())) {
            throw ApiException.conflict("This student has already submitted a solution");
        }
        Instant now = Instant.now();
        if (assignment.getDueAt() != null && now.isAfter(assignment.getDueAt())) {
            throw ApiException.conflict("The assignment deadline has passed");
        }
        var submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setSubmittedAt(now);
        submission.setContent(input.content());
        return view(submissions.save(submission));
    }

    @Transactional
    public SubmissionView grade(Long id, GradeInput input) {
        Long assignmentId = submissions.findAssignmentId(id)
                .orElseThrow(() -> ApiException.missing("Submission", id));
        var assignment = AssignmentService.requireForUpdate(assignments, assignmentId);
        var submission = Lookup.require(submissions, id, "Submission");
        var instructor = assignment.getLesson().getModule().getCourse().getInstructor();
        if (!instructor.getId().equals(input.teacherId())) {
            throw ApiException.forbidden("Only the course instructor may grade this submission");
        }
        if (input.score() > assignment.getMaxScore()) {
            throw ApiException.invalid("Score exceeds the assignment maximum of " + assignment.getMaxScore());
        }
        submission.setScore(input.score());
        submission.setFeedback(input.feedback());
        return view(submission);
    }

    public SubmissionView get(Long id) {
        return view(Lookup.require(submissions, id, "Submission"));
    }

    public List<SubmissionView> byAssignment(Long assignmentId) {
        Lookup.require(assignments, assignmentId, "Assignment");
        return submissions.findAllByAssignmentIdOrderById(assignmentId).stream().map(this::view).toList();
    }

    public List<SubmissionView> byStudent(Long studentId) {
        Lookup.require(users, studentId, "User");
        return submissions.findAllByStudentIdOrderById(studentId).stream().map(this::view).toList();
    }

    private SubmissionView view(Submission submission) {
        return new SubmissionView(submission.getId(), submission.getAssignment().getId(),
                submission.getStudent().getId(), submission.getSubmittedAt(), submission.getContent(),
                submission.getScore(), submission.getFeedback());
    }
}
