package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.AnswerOptionInput;
import ru.andrewkir.api.CatalogDtos.AnswerOptionView;
import ru.andrewkir.entity.AnswerOption;
import ru.andrewkir.service.AnswerOptionService;

@RestController
@RequestMapping("/api/answer-options")
public class AnswerOptionController extends CrudController<AnswerOption, AnswerOptionInput, AnswerOptionView> {
    public AnswerOptionController(AnswerOptionService service) {
        super(service, AnswerOptionView::id);
    }
}
