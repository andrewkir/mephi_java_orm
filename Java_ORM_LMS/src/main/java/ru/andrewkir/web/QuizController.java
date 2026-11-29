package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.QuizInput;
import ru.andrewkir.api.CatalogDtos.QuizView;
import ru.andrewkir.entity.Quiz;
import ru.andrewkir.service.QuizService;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController extends CrudController<Quiz, QuizInput, QuizView> {
    public QuizController(QuizService service) {
        super(service, QuizView::id);
    }
}
