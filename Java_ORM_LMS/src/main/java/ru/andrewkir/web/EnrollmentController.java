package ru.andrewkir.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.andrewkir.api.CatalogDtos.CourseView;
import ru.andrewkir.api.CatalogDtos.UserView;
import ru.andrewkir.api.LearningDtos.*;
import ru.andrewkir.service.EnrollmentService;

import java.util.List;

import static ru.andrewkir.web.CreatedResponse.created;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService service;

    @PostMapping("/enrollments")
    public ResponseEntity<EnrollmentView> create(@Valid @RequestBody EnrollmentInput input) {
        return created("/enrollments", service.enroll(input), EnrollmentView::id);
    }

    @GetMapping("/enrollments/{id}")
    public EnrollmentView get(@PathVariable Long id) {
        return service.get(id);
    }

    @DeleteMapping("/enrollments/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.withdraw(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/courses/{id}/students")
    public List<UserView> students(@PathVariable Long id) {
        return service.students(id);
    }

    @GetMapping("/users/{id}/courses")
    public List<CourseView> courses(@PathVariable Long id) {
        return service.courses(id);
    }
}
