package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.CategoryInput;
import ru.andrewkir.api.CatalogDtos.CategoryView;
import ru.andrewkir.entity.Category;
import ru.andrewkir.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController extends CrudController<Category, CategoryInput, CategoryView> {
    public CategoryController(CategoryService service) {
        super(service, CategoryView::id);
    }
}
