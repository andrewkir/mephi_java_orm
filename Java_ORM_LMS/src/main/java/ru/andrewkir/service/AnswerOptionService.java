package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.AnswerOptionInput;
import ru.andrewkir.api.CatalogDtos.AnswerOptionView;
import ru.andrewkir.entity.AnswerOption;
import ru.andrewkir.repository.AnswerOptionRepository;
import ru.andrewkir.repository.QuestionRepository;

@Service
public class AnswerOptionService extends CrudService<AnswerOption, AnswerOptionInput, AnswerOptionView> {
    private final QuestionRepository questionRepository;

    public AnswerOptionService(AnswerOptionRepository answerOptionRepository,
            QuestionRepository questionRepository) {
        super(answerOptionRepository, "AnswerOption");
        this.questionRepository = questionRepository;
    }

    @Override
    protected AnswerOption newEntity() {
        return new AnswerOption();
    }

    @Override
    protected void apply(AnswerOption entity, AnswerOptionInput input) {
        Lookup.sameParent(entity.getId() == null ? null : entity.getQuestion().getId(),
                input.questionId(), "question");
        entity.setQuestion(Lookup.require(questionRepository, input.questionId(), "Question"));
        entity.setText(input.text());
        entity.setCorrect(input.correct());
    }

    @Override
    protected AnswerOptionView view(AnswerOption entity) {
        return new AnswerOptionView(entity.getId(), entity.getQuestion().getId(),
                entity.getText());
    }
}
