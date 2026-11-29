package ru.andrewkir.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.andrewkir.api.LearningDtos.*;
import ru.andrewkir.service.ReviewService;

import java.util.List;

import static ru.andrewkir.web.CreatedResponse.created;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService service;

    @PostMapping("/courses/{id}/reviews")
    public ResponseEntity<ReviewView> create(@PathVariable Long id, @Valid @RequestBody ReviewInput input) {
        return created("/reviews", service.create(id, input), ReviewView::id);
    }

    @GetMapping("/courses/{id}/reviews")
    public List<ReviewView> list(@PathVariable Long id) {
        return service.list(id);
    }

    @GetMapping("/reviews/{id}")
    public ReviewView get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/reviews/{id}")
    public ReviewView update(@PathVariable Long id, @Valid @RequestBody ReviewInput input) {
        return service.update(id, input);
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
