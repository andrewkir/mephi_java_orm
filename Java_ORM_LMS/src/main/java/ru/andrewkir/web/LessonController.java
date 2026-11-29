package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.LessonInput;
import ru.andrewkir.api.CatalogDtos.LessonView;
import ru.andrewkir.entity.Lesson;
import ru.andrewkir.service.LessonService;

@RestController
@RequestMapping("/api/lessons")
public class LessonController extends CrudController<Lesson, LessonInput, LessonView> {
    public LessonController(LessonService service) {
        super(service, LessonView::id);
    }
}
