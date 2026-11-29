package ru.andrewkir.api;

import jakarta.validation.constraints.*;
import ru.andrewkir.entity.QuestionType;
import ru.andrewkir.entity.Role;

import java.time.Instant;
import java.util.Set;

public final class CatalogDtos {
    private CatalogDtos() {
    }

    public record UserInput(@NotBlank @Size(max = 80) String username,
            @NotBlank @Size(max = 254) @Email String email,
            @NotNull Role role) {
    }

    public record UserView(Long id, String username,
            String email,
            Role role) {
    }

    public record ProfileInput(@NotNull @Positive Long userId,
            @NotBlank @Size(max = 160) String fullName,
            @Size(max = 4000) String bio,
            @Size(max = 500) String avatarUrl) {
    }

    public record ProfileView(Long id, Long userId,
            String fullName,
            String bio,
            String avatarUrl) {
    }

    public record CategoryInput(@NotBlank @Size(max = 120) String name,
            @Size(max = 2000) String description) {
    }

    public record CategoryView(Long id, String name,
            String description) {
    }

    public record TagInput(@NotBlank @Size(max = 80) String name) {
    }

    public record TagView(Long id, String name) {
    }

    public record CourseInput(@NotNull @Positive Long categoryId,
            @NotNull @Positive Long instructorId,
            @NotBlank @Size(max = 160) String title,
            @Size(max = 4000) String description,
            Set<@NotNull @Positive Long> tagIds) {
    }

    public record CourseView(Long id, Long categoryId,
            Long instructorId,
            String title,
            String description,
            Set<Long> tagIds) {
    }

    public record ModuleInput(@NotNull @Positive Long courseId,
            @NotBlank @Size(max = 160) String title,
            @NotNull @PositiveOrZero Integer position) {
    }

    public record ModuleView(Long id, Long courseId,
            String title,
            Integer position) {
    }

    public record LessonInput(@NotNull @Positive Long moduleId,
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 12000) String content,
            @NotNull @PositiveOrZero Integer position) {
    }

    public record LessonView(Long id, Long moduleId,
            String title,
            String content,
            Integer position) {
    }

    public record AssignmentInput(@NotNull @Positive Long lessonId,
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 8000) String description,
            Instant dueAt,
            @NotNull @Positive Integer maxScore) {
    }

    public record AssignmentView(Long id, Long lessonId,
            String title,
            String description,
            Instant dueAt,
            Integer maxScore) {
    }

    public record QuizInput(@NotNull @Positive Long moduleId,
            @NotBlank @Size(max = 160) String title) {
    }

    public record QuizView(Long id, Long moduleId,
            String title) {
    }

    public record QuestionInput(@NotNull @Positive Long quizId,
            @NotBlank @Size(max = 2000) String text,
            @NotNull QuestionType type) {
    }

    public record QuestionView(Long id, Long quizId,
            String text,
            QuestionType type) {
    }

    public record AnswerOptionInput(@NotNull @Positive Long questionId,
            @NotBlank @Size(max = 1000) String text,
            @NotNull Boolean correct) {
    }

    public record AnswerOptionView(Long id, Long questionId,
            String text) {
    }
}
