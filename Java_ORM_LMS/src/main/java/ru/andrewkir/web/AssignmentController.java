package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.AssignmentInput;
import ru.andrewkir.api.CatalogDtos.AssignmentView;
import ru.andrewkir.entity.Assignment;
import ru.andrewkir.service.AssignmentService;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController extends CrudController<Assignment, AssignmentInput, AssignmentView> {
    public AssignmentController(AssignmentService service) {
        super(service, AssignmentView::id);
    }
}
