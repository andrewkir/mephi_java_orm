package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.CategoryInput;
import ru.andrewkir.api.CatalogDtos.CategoryView;
import ru.andrewkir.entity.Category;
import ru.andrewkir.repository.CategoryRepository;

@Service
public class CategoryService extends CrudService<Category, CategoryInput, CategoryView> {
    public CategoryService(CategoryRepository categoryRepository) {
        super(categoryRepository, "Category");
    }

    @Override
    protected Category newEntity() {
        return new Category();
    }

    @Override
    protected void apply(Category entity, CategoryInput input) {
        entity.setName(input.name());
        entity.setDescription(input.description());
    }

    @Override
    protected CategoryView view(Category entity) {
        return new CategoryView(entity.getId(), entity.getName(),
                entity.getDescription());
    }
}
