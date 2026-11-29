package ru.andrewkir.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import ru.andrewkir.api.LearningDtos.AnswerInput;
import ru.andrewkir.service.QuizGrader.QuestionKey;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ru.andrewkir.entity.QuestionType.MULTIPLE_CHOICE;
import static ru.andrewkir.entity.QuestionType.SINGLE_CHOICE;

class QuizGraderTest {
    private final QuestionKey single = new QuestionKey(1L, SINGLE_CHOICE, Map.of(11L, true, 12L, false));
    private final QuestionKey multiple = new QuestionKey(2L, MULTIPLE_CHOICE, Map.of(21L, true, 22L, true, 23L, false));

    @Test
    void awardsOnePointForEachExactAnswer() {
        assertThat(QuizGrader.countCorrect(List.of(single, multiple),
                List.of(answer(1, 11L), answer(2, 21L, 22L)))).isEqualTo(2);
    }

    @Test
    void wrongAndMissingAnswersEarnNoPoints() {
        assertThat(QuizGrader.countCorrect(List.of(single, multiple),
                List.of(answer(1, 12L)))).isZero();
    }

    @Test
    void requiresTheFullCorrectSetForMultipleChoice() {
        assertThat(QuizGrader.countCorrect(List.of(multiple), List.of(answer(2, 21L)))).isZero();
        assertThat(QuizGrader.countCorrect(List.of(multiple), List.of(answer(2, 21L, 22L, 23L)))).isZero();
    }

    @Test
    void rejectsMultipleOptionsForSingleChoice() {
        assertRejected(List.of(single), List.of(answer(1, 11L, 12L)), HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsOptionsFromOtherQuestions() {
        assertRejected(List.of(single), List.of(answer(1, 21L)), HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsQuestionsFromOtherQuizzes() {
        assertRejected(List.of(single), List.of(answer(2, 21L)), HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsDuplicateAnswersForTheSameQuestion() {
        assertRejected(List.of(single), List.of(answer(1, 11L), answer(1, 12L)), HttpStatus.BAD_REQUEST);
    }

    @Test
    void rejectsIncompleteQuizConfiguration() {
        assertRejected(List.of(), List.of(), HttpStatus.CONFLICT);
        var invalid = new QuestionKey(1L, SINGLE_CHOICE, Map.of(11L, true, 12L, true));
        assertRejected(List.of(invalid), List.of(answer(1, 11L)), HttpStatus.CONFLICT);
    }

    private AnswerInput answer(long question, Long... options) {
        return new AnswerInput(question, Set.of(options));
    }

    private void assertRejected(List<QuestionKey> questions, List<AnswerInput> answers, HttpStatus expected) {
        assertThatThrownBy(() -> QuizGrader.countCorrect(questions, answers))
                .isInstanceOfSatisfying(ApiException.class, error -> assertThat(error.status()).isEqualTo(expected));
    }
}
