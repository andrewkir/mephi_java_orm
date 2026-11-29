package ru.andrewkir.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.CourseInput;
import ru.andrewkir.api.CatalogDtos.CourseView;
import ru.andrewkir.api.LearningDtos.CourseOutline;
import ru.andrewkir.entity.Course;
import ru.andrewkir.service.CourseService;

@RestController
@RequestMapping("/api/courses")
public class CourseController extends CrudController<Course, CourseInput, CourseView> {
    private final CourseService courses;

    public CourseController(CourseService service) {
        super(service, CourseView::id);
        this.courses = service;
    }

    @GetMapping("/{id}/outline")
    public CourseOutline outline(@PathVariable Long id) {
        return courses.outline(id);
    }
}
