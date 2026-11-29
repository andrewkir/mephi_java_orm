package ru.andrewkir.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.andrewkir.api.LearningDtos.*;
import ru.andrewkir.service.QuizAttemptService;

import java.util.List;

import static ru.andrewkir.web.CreatedResponse.created;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizAttemptController {
    private final QuizAttemptService service;

    @GetMapping("/quizzes/{id}/content")
    public QuizContent content(@PathVariable Long id) {
        return service.content(id);
    }

    @PostMapping("/quizzes/{id}/attempts")
    public ResponseEntity<ResultView> attempt(@PathVariable Long id, @Valid @RequestBody AttemptInput input) {
        return created("/quiz-results", service.attempt(id, input), ResultView::id);
    }

    @GetMapping("/quiz-results/{id}")
    public ResultView get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/quizzes/{id}/attempts")
    public List<ResultView> byQuiz(@PathVariable Long id) {
        return service.byQuiz(id);
    }

    @GetMapping("/users/{id}/quiz-results")
    public List<ResultView> byStudent(@PathVariable Long id) {
        return service.byStudent(id);
    }

    @GetMapping("/courses/{id}/quiz-results")
    public List<ResultView> byCourse(@PathVariable Long id) {
        return service.byCourse(id);
    }
}
