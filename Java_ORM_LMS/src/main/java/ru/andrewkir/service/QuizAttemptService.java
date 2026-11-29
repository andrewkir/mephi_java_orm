package ru.andrewkir.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.andrewkir.api.LearningDtos.*;
import ru.andrewkir.entity.AnswerOption;
import ru.andrewkir.entity.QuizSubmission;
import ru.andrewkir.repository.CourseRepository;
import ru.andrewkir.repository.QuizRepository;
import ru.andrewkir.repository.QuizSubmissionRepository;
import ru.andrewkir.repository.UserRepository;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizAttemptService {
    private final QuizRepository quizzes;
    private final QuizSubmissionRepository results;
    private final EnrollmentService enrollments;
    private final QuizService quizService;
    private final UserRepository users;
    private final CourseRepository courses;

    public QuizContent content(Long id) {
        var quiz = Lookup.require(quizzes, id, "Quiz");
        var questions = quiz.getQuestions().stream().map(question -> new QuestionContent(
                question.getId(), question.getText(), question.getType(),
                question.getOptions().stream().map(option -> new OptionContent(
                        option.getId(), option.getText())).toList())).toList();
        return new QuizContent(quizService.view(quiz), questions);
    }

    @Transactional
    public ResultView attempt(Long quizId, AttemptInput input) {
        var quiz = Lookup.require(quizzes, quizId, "Quiz");
        var student = enrollments.requireEnrolledStudent(quiz.getModule().getCourse().getId(), input.studentId());
        var questions = quiz.getQuestions().stream().map(question -> new QuizGrader.QuestionKey(
                question.getId(), question.getType(), question.getOptions().stream().collect(
                        Collectors.toMap(AnswerOption::getId, AnswerOption::getCorrect)))).toList();

        var result = new QuizSubmission();
        result.setQuiz(quiz);
        result.setStudent(student);
        result.setCorrectAnswers(QuizGrader.countCorrect(questions, input.answers()));
        result.setTotalQuestions(questions.size());
        result.setTakenAt(Instant.now());
        return view(results.save(result));
    }

    public ResultView get(Long id) {
        return view(Lookup.require(results, id, "QuizSubmission"));
    }

    public List<ResultView> byQuiz(Long quizId) {
        Lookup.require(quizzes, quizId, "Quiz");
        return results.findAllByQuizIdOrderById(quizId).stream().map(this::view).toList();
    }

    public List<ResultView> byStudent(Long studentId) {
        Lookup.require(users, studentId, "User");
        return results.findAllByStudentIdOrderById(studentId).stream().map(this::view).toList();
    }

    public List<ResultView> byCourse(Long courseId) {
        Lookup.require(courses, courseId, "Course");
        return results.findAllByQuizModuleCourseIdOrderById(courseId).stream().map(this::view).toList();
    }

    private ResultView view(QuizSubmission result) {
        int percentage = (int) Math.round(100.0 * result.getCorrectAnswers() / result.getTotalQuestions());
        return new ResultView(result.getId(), result.getQuiz().getId(), result.getStudent().getId(),
                result.getCorrectAnswers(), result.getTotalQuestions(), percentage, result.getTakenAt());
    }
}
