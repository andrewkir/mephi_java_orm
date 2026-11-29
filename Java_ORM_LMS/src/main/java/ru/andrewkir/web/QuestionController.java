package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.QuestionInput;
import ru.andrewkir.api.CatalogDtos.QuestionView;
import ru.andrewkir.entity.Question;
import ru.andrewkir.service.QuestionService;

@RestController
@RequestMapping("/api/questions")
public class QuestionController extends CrudController<Question, QuestionInput, QuestionView> {
    public QuestionController(QuestionService service) {
        super(service, QuestionView::id);
    }
}
