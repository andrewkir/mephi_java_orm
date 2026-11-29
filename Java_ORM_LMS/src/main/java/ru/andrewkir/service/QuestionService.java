package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.QuestionInput;
import ru.andrewkir.api.CatalogDtos.QuestionView;
import ru.andrewkir.entity.Question;
import ru.andrewkir.repository.QuestionRepository;
import ru.andrewkir.repository.QuizRepository;

@Service
public class QuestionService extends CrudService<Question, QuestionInput, QuestionView> {
    private final QuizRepository quizRepository;

    public QuestionService(QuestionRepository questionRepository,
            QuizRepository quizRepository) {
        super(questionRepository, "Question");
        this.quizRepository = quizRepository;
    }

    @Override
    protected Question newEntity() {
        return new Question();
    }

    @Override
    protected void apply(Question entity, QuestionInput input) {
        Lookup.sameParent(entity.getId() == null ? null : entity.getQuiz().getId(),
                input.quizId(), "quiz");
        entity.setQuiz(Lookup.require(quizRepository, input.quizId(), "Quiz"));
        entity.setText(input.text());
        entity.setType(input.type());
    }

    @Override
    protected QuestionView view(Question entity) {
        return new QuestionView(entity.getId(), entity.getQuiz().getId(),
                entity.getText(),
                entity.getType());
    }
}
