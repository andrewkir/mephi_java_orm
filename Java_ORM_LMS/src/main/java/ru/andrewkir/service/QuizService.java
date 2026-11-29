package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.QuizInput;
import ru.andrewkir.api.CatalogDtos.QuizView;
import ru.andrewkir.entity.Quiz;
import ru.andrewkir.repository.ModuleRepository;
import ru.andrewkir.repository.QuizRepository;

@Service
public class QuizService extends CrudService<Quiz, QuizInput, QuizView> {
    private final ModuleRepository moduleRepository;

    public QuizService(QuizRepository quizRepository,
            ModuleRepository moduleRepository) {
        super(quizRepository, "Quiz");
        this.moduleRepository = moduleRepository;
    }

    @Override
    protected Quiz newEntity() {
        return new Quiz();
    }

    @Override
    protected void apply(Quiz entity, QuizInput input) {
        Lookup.sameParent(entity.getId() == null ? null : entity.getModule().getId(),
                input.moduleId(), "module");
        entity.setModule(Lookup.require(moduleRepository, input.moduleId(), "Module"));
        entity.setTitle(input.title());
    }

    @Override
    protected QuizView view(Quiz entity) {
        return new QuizView(entity.getId(), entity.getModule().getId(),
                entity.getTitle());
    }
}
