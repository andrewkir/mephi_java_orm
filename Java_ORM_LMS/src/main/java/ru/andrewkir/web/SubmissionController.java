package ru.andrewkir.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.andrewkir.api.LearningDtos.*;
import ru.andrewkir.service.SubmissionService;

import java.util.List;

import static ru.andrewkir.web.CreatedResponse.created;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubmissionController {
    private final SubmissionService service;

    @PostMapping("/assignments/{id}/submissions")
    public ResponseEntity<SubmissionView> submit(@PathVariable Long id, @Valid @RequestBody SubmissionInput input) {
        return created("/submissions", service.submit(id, input), SubmissionView::id);
    }

    @GetMapping("/submissions/{id}")
    public SubmissionView get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/submissions/{id}/grade")
    public SubmissionView grade(@PathVariable Long id, @Valid @RequestBody GradeInput input) {
        return service.grade(id, input);
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<SubmissionView> byAssignment(@PathVariable Long id) {
        return service.byAssignment(id);
    }

    @GetMapping("/users/{id}/submissions")
    public List<SubmissionView> byStudent(@PathVariable Long id) {
        return service.byStudent(id);
    }
}
