package ru.andrewkir.service;

import ru.andrewkir.api.LearningDtos.AnswerInput;
import ru.andrewkir.entity.QuestionType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

final class QuizGrader {
    private QuizGrader() {
    }

    record QuestionKey(Long id, QuestionType type, Map<Long, Boolean> options) {
        Set<Long> correctOptions() {
            return options.entrySet().stream().filter(Map.Entry::getValue)
                    .map(Map.Entry::getKey).collect(Collectors.toSet());
        }
    }

    static int countCorrect(List<QuestionKey> questions, List<AnswerInput> answers) {
        if (questions.isEmpty()) {
            throw ApiException.conflict("The quiz has no questions");
        }
        Map<Long, Set<Long>> selected = new HashMap<>();
        for (AnswerInput answer : answers) {
            if (selected.putIfAbsent(answer.questionId(), answer.optionIds()) != null) {
                throw ApiException.invalid("Question " + answer.questionId() + " was answered more than once");
            }
        }

        int score = 0;
        for (QuestionKey question : questions) {
            Set<Long> correct = question.correctOptions();
            boolean singleChoice = question.type() == QuestionType.SINGLE_CHOICE;
            if (question.options().size() < 2 || correct.isEmpty() || (singleChoice && correct.size() != 1)) {
                throw ApiException.conflict("Question " + question.id() + " has an invalid answer key");
            }

            Set<Long> choice = selected.remove(question.id());
            if (choice == null) {
                continue;
            }
            if (!question.options().keySet().containsAll(choice) || (singleChoice && choice.size() != 1)) {
                throw ApiException.invalid("Invalid options for question " + question.id());
            }
            if (correct.equals(choice)) {
                score++;
            }
        }
        if (!selected.isEmpty()) {
            throw ApiException.invalid("An answer references a question outside this quiz");
        }
        return score;
    }
}
