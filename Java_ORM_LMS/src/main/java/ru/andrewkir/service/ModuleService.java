package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.ModuleInput;
import ru.andrewkir.api.CatalogDtos.ModuleView;
import ru.andrewkir.entity.Module;
import ru.andrewkir.repository.CourseRepository;
import ru.andrewkir.repository.ModuleRepository;

@Service
public class ModuleService extends CrudService<Module, ModuleInput, ModuleView> {
    private final CourseRepository courseRepository;

    public ModuleService(ModuleRepository moduleRepository,
            CourseRepository courseRepository) {
        super(moduleRepository, "Module");
        this.courseRepository = courseRepository;
    }

    @Override
    protected Module newEntity() {
        return new Module();
    }

    @Override
    protected void apply(Module entity, ModuleInput input) {
        Lookup.sameParent(entity.getId() == null ? null : entity.getCourse().getId(),
                input.courseId(), "course");
        entity.setCourse(Lookup.require(courseRepository, input.courseId(), "Course"));
        entity.setTitle(input.title());
        entity.setPosition(input.position());
    }

    @Override
    protected ModuleView view(Module entity) {
        return new ModuleView(entity.getId(), entity.getCourse().getId(),
                entity.getTitle(),
                entity.getPosition());
    }
}
