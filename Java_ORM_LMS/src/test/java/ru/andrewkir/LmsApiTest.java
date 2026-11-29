package ru.andrewkir;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ru.andrewkir.api.CatalogDtos.*;
import ru.andrewkir.api.LearningDtos.*;
import ru.andrewkir.entity.QuestionType;
import ru.andrewkir.entity.Role;
import ru.andrewkir.repository.CourseRepository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LmsApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired CourseRepository courses;

    private long teacher;
    private long student;
    private long category;
    private long course;

    @BeforeEach
    void createCourse() throws Exception {
        teacher = createUser(Role.TEACHER);
        student = createUser(Role.STUDENT);
        category = create("/categories", new CategoryInput("Category " + UUID.randomUUID(), null));
        course = create("/courses", new CourseInput(category, teacher, "Hibernate", "Initial description", Set.of()));
    }

    @Test
    void updatesCourseAndReplacesInstructorAndTags() throws Exception {
        long tag = create("/tags", new TagInput("JPA"));
        long replacement = createUser(Role.TEACHER);
        putJson("/courses/" + course, new CourseInput(category, replacement, "Updated", "New", Set.of(tag)))
                .andExpect(status().isOk());
        mvc.perform(get("/api/courses/{id}", course)).andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated"))
                .andExpect(jsonPath("$.instructorId").value(replacement))
                .andExpect(jsonPath("$.tagIds[0]").value(tag));
    }

    @Test
    void validatesRequiredFieldsAndRoleForCourses() throws Exception {
        postJson("/courses", new CourseInput(category, teacher, " ", null, Set.of()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.title").exists());
        postJson("/courses", new CourseInput(category, student, "Invalid teacher", null, Set.of()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").value(
                        "User " + student + " must have role TEACHER"));
        postJson("/courses", Map.of("title", "Incomplete", "unexpected", 1))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void returnsNotFoundForUnknownResourcesAndParents() throws Exception {
        mvc.perform(get("/api/courses/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound());
        postJson("/modules", new ModuleInput(Long.MAX_VALUE, "Orphan", 1)).andExpect(status().isNotFound());
    }

    @Test
    void returnsCourseOutlineAndDemonstratesDetachedLazyCollection() throws Exception {
        long later = create("/modules", new ModuleInput(course, "Later", 2));
        long first = create("/modules", new ModuleInput(course, "First", 1));
        long lesson = create("/lessons", new LessonInput(first, "Mappings", "Entity lifecycle", 1));

        var detached = courses.findById(course).orElseThrow();
        assertThat(Hibernate.isInitialized(detached.getModules())).isFalse();
        assertThatThrownBy(() -> detached.getModules().size()).isInstanceOf(LazyInitializationException.class);

        mvc.perform(get("/api/courses/{id}/outline", course)).andExpect(status().isOk())
                .andExpect(jsonPath("$.modules[0].id").value(first))
                .andExpect(jsonPath("$.modules[0].lessons[0].id").value(lesson))
                .andExpect(jsonPath("$.modules[1].id").value(later));
    }

    @Test
    void deletesOwnedContentButKeepsSharedUserAndCategory() throws Exception {
        var content = createAssignment(null);
        long enrollment = enroll();
        long submission = create("/assignments/" + content.assignment() + "/submissions",
                new SubmissionInput(student, "Answer"));
        mvc.perform(delete("/api/categories/{id}", category)).andExpect(status().isConflict());
        mvc.perform(delete("/api/courses/{id}", course)).andExpect(status().isNoContent());
        mvc.perform(get("/api/courses/{id}", course)).andExpect(status().isNotFound());
        mvc.perform(get("/api/modules/{id}", content.module())).andExpect(status().isNotFound());
        mvc.perform(get("/api/lessons/{id}", content.lesson())).andExpect(status().isNotFound());
        mvc.perform(get("/api/assignments/{id}", content.assignment())).andExpect(status().isNotFound());
        mvc.perform(get("/api/submissions/{id}", submission)).andExpect(status().isNotFound());
        mvc.perform(get("/api/enrollments/{id}", enrollment)).andExpect(status().isNotFound());
        mvc.perform(get("/api/users/{id}", teacher)).andExpect(status().isOk());
        mvc.perform(get("/api/categories/{id}", category)).andExpect(status().isOk());
    }

    @Test
    void enrollsOnceListsBothDirectionsAndWithdraws() throws Exception {
        long enrollment = enroll();
        postJson("/enrollments", new EnrollmentInput(course, student)).andExpect(status().isConflict());
        postJson("/enrollments", new EnrollmentInput(course, teacher)).andExpect(status().isBadRequest());
        mvc.perform(get("/api/courses/{id}/students", course)).andExpect(jsonPath("$[0].id").value(student));
        mvc.perform(get("/api/users/{id}/courses", student)).andExpect(jsonPath("$[0].id").value(course));
        mvc.perform(delete("/api/enrollments/{id}", enrollment)).andExpect(status().isNoContent());
        mvc.perform(get("/api/users/{id}/courses", student)).andExpect(jsonPath("$").isEmpty());
        assertThat(enroll()).isNotEqualTo(enrollment);
    }

    @Test
    void acceptsAndGradesOneSubmissionPerStudent() throws Exception {
        long assignment = createAssignment(null).assignment();
        String endpoint = "/assignments/" + assignment + "/submissions";
        var answer = new SubmissionInput(student, "My solution");
        postJson(endpoint, answer).andExpect(status().isForbidden());
        enroll();
        long submission = create(endpoint, answer);
        postJson(endpoint, answer).andExpect(status().isConflict());
        String grade = "/submissions/" + submission + "/grade";
        putJson(grade, new GradeInput(student, 9, null)).andExpect(status().isForbidden());
        putJson(grade, new GradeInput(teacher, 11, null)).andExpect(status().isBadRequest());
        putJson(grade, new GradeInput(teacher, 9, "Good")).andExpect(status().isOk());
        mvc.perform(get("/api/users/{id}/submissions", student))
                .andExpect(jsonPath("$[0].score").value(9)).andExpect(jsonPath("$[0].feedback").value("Good"));
        mvc.perform(get("/api/assignments/{id}/submissions", assignment))
                .andExpect(jsonPath("$[0].id").value(submission));
    }

    @Test
    void rejectsSubmissionsAfterTheDeadline() throws Exception {
        enroll();
        long assignment = createAssignment(Instant.parse("2000-01-01T00:00:00Z")).assignment();
        postJson("/assignments/" + assignment + "/submissions", new SubmissionInput(student, "Late"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.detail").value("The assignment deadline has passed"));
    }

    @Test
    void evaluatesQuizPersistsResultAndHidesAnswerKey() throws Exception {
        long module = create("/modules", new ModuleInput(course, "Quiz module", 1));
        long quiz = create("/quizzes", new QuizInput(module, "Quiz"));
        long question = create("/questions", new QuestionInput(quiz, "Choose A", QuestionType.SINGLE_CHOICE));
        long correct = create("/answer-options", new AnswerOptionInput(question, "A", true));
        create("/answer-options", new AnswerOptionInput(question, "B", false));
        mvc.perform(get("/api/quizzes/{id}/content", quiz))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions[0].options[0].text").value("A"))
                .andExpect(jsonPath("$.questions[0].options[0].correct").doesNotExist());
        mvc.perform(get("/api/answer-options/{id}", correct)).andExpect(jsonPath("$.correct").doesNotExist());

        enroll();
        String attempts = "/quizzes/" + quiz + "/attempts";
        postJson(attempts, new AttemptInput(student, List.of(new AnswerInput(question, Set.of(Long.MAX_VALUE)))))
                .andExpect(status().isBadRequest());
        long result = create(attempts, new AttemptInput(student, List.of(new AnswerInput(question, Set.of(correct)))));
        mvc.perform(get("/api/quiz-results/{id}", result)).andExpect(jsonPath("$.correctAnswers").value(1))
                .andExpect(jsonPath("$.totalQuestions").value(1)).andExpect(jsonPath("$.percentage").value(100));
        mvc.perform(get("/api/quizzes/{id}/attempts", quiz)).andExpect(jsonPath("$[0].id").value(result));
        mvc.perform(get("/api/courses/{id}/quiz-results", course)).andExpect(jsonPath("$[0].id").value(result));
        mvc.perform(get("/api/users/{id}/quiz-results", student)).andExpect(jsonPath("$[0].id").value(result));
    }

    @Test
    void enforcesUniqueUsernameAndOneProfilePerUser() throws Exception {
        var username = "unique-" + UUID.randomUUID();
        long user = create("/users", new UserInput(username, username + "@example.org", Role.STUDENT));
        postJson("/users", new UserInput(username.toUpperCase(java.util.Locale.ROOT), "other@example.org", Role.STUDENT))
                .andExpect(status().isConflict());
        var profile = new ProfileInput(user, "Full name", null, null);
        long profileId = create("/profiles", profile);
        postJson("/profiles", profile).andExpect(status().isConflict());
        mvc.perform(delete("/api/users/{id}", user)).andExpect(status().isNoContent());
        mvc.perform(get("/api/profiles/{id}", profileId)).andExpect(status().isNotFound());
    }

    @Test
    void createsValidatesUpdatesAndDeletesReview() throws Exception {
        enroll();
        String endpoint = "/courses/" + course + "/reviews";
        postJson(endpoint, new ReviewInput(student, 6, null)).andExpect(status().isBadRequest());
        long review = create(endpoint, new ReviewInput(student, 5, "Great"));
        postJson(endpoint, new ReviewInput(student, 4, null)).andExpect(status().isConflict());
        putJson("/reviews/" + review, new ReviewInput(student, 4, "Updated")).andExpect(status().isOk());
        mvc.perform(get("/api" + endpoint)).andExpect(jsonPath("$[0].rating").value(4));
        mvc.perform(delete("/api/reviews/{id}", review)).andExpect(status().isNoContent());
        mvc.perform(get("/api" + endpoint)).andExpect(jsonPath("$").isEmpty());
    }

    private long createUser(Role role) throws Exception {
        String name = "user-" + UUID.randomUUID();
        return create("/users", new UserInput(name, name + "@example.org", role));
    }

    private long enroll() throws Exception {
        return create("/enrollments", new EnrollmentInput(course, student));
    }

    private AssignmentHierarchy createAssignment(Instant dueAt) throws Exception {
        long module = create("/modules", new ModuleInput(course, "Module", 1));
        long lesson = create("/lessons", new LessonInput(module, "Lesson", "Content", 1));
        long assignment = create("/assignments", new AssignmentInput(lesson, "Task", "Description", dueAt, 10));
        return new AssignmentHierarchy(module, lesson, assignment);
    }

    private long create(String path, Object input) throws Exception {
        var response = postJson(path, input).andExpect(status().isCreated())
                .andExpect(header().exists("Location")).andReturn().getResponse();
        JsonNode body = json.readTree(response.getContentAsByteArray());
        return body.required("id").asLong();
    }

    private ResultActions postJson(String path, Object input) throws Exception {
        return mvc.perform(post("/api" + path).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsBytes(input)));
    }

    private ResultActions putJson(String path, Object input) throws Exception {
        return mvc.perform(put("/api" + path).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsBytes(input)));
    }

    private record AssignmentHierarchy(long module, long lesson, long assignment) {
    }
}
