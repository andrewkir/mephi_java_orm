package ru.andrewkir.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import ru.andrewkir.api.CatalogDtos.CourseView;
import ru.andrewkir.api.CatalogDtos.QuizView;
import ru.andrewkir.entity.QuestionType;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class LearningDtos {
    private LearningDtos() {
    }

    public record EnrollmentInput(@NotNull @Positive Long courseId, @NotNull @Positive Long studentId) {
    }

    public record EnrollmentView(Long id, Long courseId, Long studentId, Instant enrolledAt) {
    }

    public record SubmissionInput(@NotNull @Positive Long studentId, @NotBlank @Size(max = 12000) String content) {
    }

    public record GradeInput(@NotNull @Positive Long teacherId, @NotNull @PositiveOrZero Integer score,
                             @Size(max = 4000) String feedback) {
    }

    public record SubmissionView(Long id, Long assignmentId, Long studentId, Instant submittedAt,
                                 String content, Integer score, String feedback) {
    }

    public record AttemptInput(@NotNull @Positive Long studentId,
                               @NotNull @Size(max = 1000) List<@NotNull @Valid AnswerInput> answers) {
    }

    public record AnswerInput(@NotNull @Positive Long questionId,
                              @NotEmpty Set<@NotNull @Positive Long> optionIds) {
    }

    public record ResultView(Long id, Long quizId, Long studentId, int correctAnswers, int totalQuestions,
                             int percentage, Instant takenAt) {
    }

    public record QuizContent(QuizView quiz, List<QuestionContent> questions) {
    }

    public record QuestionContent(Long id, String text, QuestionType type, List<OptionContent> options) {
    }

    public record OptionContent(Long id, String text) {
    }

    public record ReviewInput(@NotNull @Positive Long studentId, @NotNull @Min(1) @Max(5) Integer rating,
                              @Size(max = 4000) String comment) {
    }

    public record ReviewView(Long id, Long courseId, Long studentId, int rating, String comment, Instant createdAt) {
    }

    public record Item(Long id, String title) {
    }

    public record CourseOutline(CourseView course, List<ModuleOutline> modules) {
    }

    public record ModuleOutline(Long id, String title, int position, List<LessonOutline> lessons, Item quiz) {
    }

    public record LessonOutline(Long id, String title, int position, List<Item> assignments) {
    }
}
