package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.CourseInput;
import ru.andrewkir.api.CatalogDtos.CourseView;
import ru.andrewkir.api.LearningDtos.CourseOutline;
import ru.andrewkir.api.LearningDtos.Item;
import ru.andrewkir.api.LearningDtos.LessonOutline;
import ru.andrewkir.api.LearningDtos.ModuleOutline;
import ru.andrewkir.entity.Course;
import ru.andrewkir.entity.Role;
import ru.andrewkir.entity.Tag;
import ru.andrewkir.repository.CategoryRepository;
import ru.andrewkir.repository.CourseRepository;
import ru.andrewkir.repository.TagRepository;
import ru.andrewkir.repository.UserRepository;

import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
public class CourseService extends CrudService<Course, CourseInput, CourseView> {
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    public CourseService(CourseRepository courseRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            TagRepository tagRepository) {
        super(courseRepository, "Course");
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
    }

    @Override
    protected Course newEntity() {
        return new Course();
    }

    @Override
    protected void apply(Course entity, CourseInput input) {
        entity.setCategory(Lookup.require(categoryRepository, input.categoryId(), "Category"));
        entity.setInstructor(Lookup.withRole(Lookup.require(userRepository, input.instructorId(), "User"), Role.TEACHER));
        entity.setTitle(input.title());
        entity.setDescription(input.description());
        entity.getTags().clear();
        if (input.tagIds() != null) {
            input.tagIds().forEach(id -> entity.getTags().add(Lookup.require(tagRepository, id, "Tag")));
        }
    }

    @Override
    protected CourseView view(Course entity) {
        return new CourseView(entity.getId(), entity.getCategory().getId(),
                entity.getInstructor().getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getTags().stream().map(Tag::getId).collect(Collectors.toCollection(TreeSet::new)));
    }

    public CourseOutline outline(Long id) {
        Course course = find(id);
        var modules = course.getModules().stream().map(module -> new ModuleOutline(
                module.getId(), module.getTitle(), module.getPosition(),
                module.getLessons().stream().map(lesson -> new LessonOutline(
                        lesson.getId(), lesson.getTitle(), lesson.getPosition(),
                        lesson.getAssignments().stream().map(assignment ->
                                new Item(assignment.getId(), assignment.getTitle())).toList())).toList(),
                module.getQuiz() == null ? null : new Item(module.getQuiz().getId(), module.getQuiz().getTitle())
        )).toList();
        return new CourseOutline(view(course), modules);
    }
}
