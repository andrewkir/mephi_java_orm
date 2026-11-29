package ru.andrewkir.config;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.andrewkir.api.CatalogDtos.*;
import ru.andrewkir.api.LearningDtos.*;
import ru.andrewkir.entity.QuestionType;
import ru.andrewkir.entity.Role;
import ru.andrewkir.repository.UserRepository;
import ru.andrewkir.service.*;

import java.util.List;
import java.util.Set;

@Slf4j
@Component
@Profile("dev")
@ConditionalOnProperty(name = "lms.demo.enabled", matchIfMissing = true)
@RequiredArgsConstructor
public class DemoData implements ApplicationRunner {
    private final EntityManager entityManager;
    private final UserRepository userRepository;
    private final UserService users;
    private final ProfileService profiles;
    private final CategoryService categories;
    private final TagService tags;
    private final CourseService courses;
    private final ModuleService modules;
    private final LessonService lessons;
    private final AssignmentService assignments;
    private final EnrollmentService enrollments;
    private final SubmissionService submissions;
    private final QuizService quizzes;
    private final QuestionService questions;
    private final AnswerOptionService options;
    private final QuizAttemptService attempts;
    private final ReviewService reviews;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() != 0) {
            return;
        }
        var teacher = users.create(new UserInput("teacher", "teacher@example.org", Role.TEACHER));
        var student = users.create(new UserInput("student", "student@example.org", Role.STUDENT));
        users.create(new UserInput("student2", "student2@example.org", Role.STUDENT));
        profiles.create(new ProfileInput(teacher.id(), "Анна Смирнова", "Преподаватель Java", null));
        var category = categories.create(new CategoryInput("Программирование", null));
        var tag = tags.create(new TagInput("Hibernate"));
        var course = courses.create(new CourseInput(category.id(), teacher.id(),
                "Основы Hibernate", "Сущности, транзакции и загрузка связей", Set.of(tag.id())));
        courses.create(new CourseInput(category.id(), teacher.id(),
                "SQL для Java-разработчика", "Запросы и целостность данных", Set.of()));
        var mapping = modules.create(new ModuleInput(course.id(), "Модель данных", 1));
        var loading = modules.create(new ModuleInput(course.id(), "Загрузка связей", 2));
        var lesson = lessons.create(new LessonInput(mapping.id(), "Сущности JPA",
                "Идентификаторы и сопоставление полей с колонками", 1));
        lessons.create(new LessonInput(loading.id(), "Ленивая загрузка",
                "Работа с прокси и коллекциями внутри транзакции", 1));
        var assignment = assignments.create(new AssignmentInput(lesson.id(), "Спроектировать связь",
                "Опишите связь курса и его модулей", null, 10));
        enrollments.enroll(new EnrollmentInput(course.id(), student.id()));
        var submission = submissions.submit(assignment.id(),
                new SubmissionInput(student.id(), "У курса несколько модулей, каждый модуль относится к одному курсу."));
        submissions.grade(submission.id(), new GradeInput(teacher.id(), 9, "Добавьте описание внешнего ключа."));
        seedQuiz(mapping.id(), student.id());
        reviews.create(course.id(), new ReviewInput(student.id(), 5, "Понятный пример связи."));
        log.info("Created demo LMS data for course {}", course.id());
    }

    private void seedQuiz(Long moduleId, Long studentId) {
        var quiz = quizzes.create(new QuizInput(moduleId, "Модель JPA"));
        var question = questions.create(new QuestionInput(quiz.id(), "Какая аннотация задаёт первичный ключ?",
                QuestionType.SINGLE_CHOICE));
        var correct = options.create(new AnswerOptionInput(question.id(), "@Id", true));
        options.create(new AnswerOptionInput(question.id(), "@Table", false));
        entityManager.flush();
        entityManager.clear();
        attempts.attempt(quiz.id(), new AttemptInput(studentId,
                List.of(new AnswerInput(question.id(), Set.of(correct.id())))));
    }
}
