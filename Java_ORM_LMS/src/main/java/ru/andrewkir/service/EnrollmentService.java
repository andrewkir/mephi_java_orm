package ru.andrewkir.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.andrewkir.api.CatalogDtos.CourseView;
import ru.andrewkir.api.CatalogDtos.UserView;
import ru.andrewkir.api.LearningDtos.EnrollmentInput;
import ru.andrewkir.api.LearningDtos.EnrollmentView;
import ru.andrewkir.entity.Enrollment;
import ru.andrewkir.entity.Role;
import ru.andrewkir.entity.User;
import ru.andrewkir.repository.CourseRepository;
import ru.andrewkir.repository.EnrollmentRepository;
import ru.andrewkir.repository.UserRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentService {
    private final EnrollmentRepository enrollments;
    private final CourseRepository courses;
    private final UserRepository users;
    private final CourseService courseService;
    private final UserService userService;

    @Transactional
    public EnrollmentView enroll(EnrollmentInput input) {
        var course = Lookup.require(courses, input.courseId(), "Course");
        var student = Lookup.withRole(Lookup.require(users, input.studentId(), "User"), Role.STUDENT);
        if (enrollments.existsByCourseIdAndStudentId(course.getId(), student.getId())) {
            throw ApiException.conflict("Student is already enrolled in this course");
        }
        var enrollment = new Enrollment();
        enrollment.setCourse(course);
        enrollment.setStudent(student);
        enrollment.setEnrolledAt(Instant.now());
        return view(enrollments.save(enrollment));
    }

    public EnrollmentView get(Long id) {
        return view(Lookup.require(enrollments, id, "Enrollment"));
    }

    @Transactional
    public void withdraw(Long id) {
        enrollments.delete(Lookup.require(enrollments, id, "Enrollment"));
    }

    public List<UserView> students(Long courseId) {
        Lookup.require(courses, courseId, "Course");
        return enrollments.findAllByCourseIdOrderById(courseId).stream()
                .map(enrollment -> userService.view(enrollment.getStudent())).toList();
    }

    public List<CourseView> courses(Long studentId) {
        Lookup.withRole(Lookup.require(users, studentId, "User"), Role.STUDENT);
        return enrollments.findAllByStudentIdOrderById(studentId).stream()
                .map(enrollment -> courseService.view(enrollment.getCourse())).toList();
    }

    User requireEnrolledStudent(Long courseId, Long studentId) {
        var student = Lookup.withRole(Lookup.require(users, studentId, "User"), Role.STUDENT);
        if (!enrollments.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw ApiException.forbidden("Student must be enrolled in this course");
        }
        return student;
    }

    private EnrollmentView view(Enrollment enrollment) {
        return new EnrollmentView(enrollment.getId(), enrollment.getCourse().getId(),
                enrollment.getStudent().getId(), enrollment.getEnrolledAt());
    }
}
