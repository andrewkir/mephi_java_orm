package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.TagInput;
import ru.andrewkir.api.CatalogDtos.TagView;
import ru.andrewkir.entity.Tag;
import ru.andrewkir.repository.TagRepository;

@Service
public class TagService extends CrudService<Tag, TagInput, TagView> {
    public TagService(TagRepository tagRepository) {
        super(tagRepository, "Tag");
    }

    @Override
    protected Tag newEntity() {
        return new Tag();
    }

    @Override
    protected void apply(Tag entity, TagInput input) {
        entity.setName(input.name());
    }

    @Override
    protected TagView view(Tag entity) {
        return new TagView(entity.getId(), entity.getName());
    }
}
