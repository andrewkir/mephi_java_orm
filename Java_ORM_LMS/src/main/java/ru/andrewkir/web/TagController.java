package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.TagInput;
import ru.andrewkir.api.CatalogDtos.TagView;
import ru.andrewkir.entity.Tag;
import ru.andrewkir.service.TagService;

@RestController
@RequestMapping("/api/tags")
public class TagController extends CrudController<Tag, TagInput, TagView> {
    public TagController(TagService service) {
        super(service, TagView::id);
    }
}
