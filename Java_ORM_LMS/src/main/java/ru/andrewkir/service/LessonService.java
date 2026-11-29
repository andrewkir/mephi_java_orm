package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.LessonInput;
import ru.andrewkir.api.CatalogDtos.LessonView;
import ru.andrewkir.entity.Lesson;
import ru.andrewkir.repository.LessonRepository;
import ru.andrewkir.repository.ModuleRepository;

@Service
public class LessonService extends CrudService<Lesson, LessonInput, LessonView> {
    private final ModuleRepository moduleRepository;

    public LessonService(LessonRepository lessonRepository,
            ModuleRepository moduleRepository) {
        super(lessonRepository, "Lesson");
        this.moduleRepository = moduleRepository;
    }

    @Override
    protected Lesson newEntity() {
        return new Lesson();
    }

    @Override
    protected void apply(Lesson entity, LessonInput input) {
        Lookup.sameParent(entity.getId() == null ? null : entity.getModule().getId(),
                input.moduleId(), "module");
        entity.setModule(Lookup.require(moduleRepository, input.moduleId(), "Module"));
        entity.setTitle(input.title());
        entity.setContent(input.content());
        entity.setPosition(input.position());
    }

    @Override
    protected LessonView view(Lesson entity) {
        return new LessonView(entity.getId(), entity.getModule().getId(),
                entity.getTitle(),
                entity.getContent(),
                entity.getPosition());
    }
}
