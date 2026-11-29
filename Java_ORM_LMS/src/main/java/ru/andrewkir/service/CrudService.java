package ru.andrewkir.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import ru.andrewkir.entity.BaseEntity;

import java.util.List;

@Transactional(readOnly = true)
public abstract class CrudService<E extends BaseEntity, I, O> {
    private final JpaRepository<E, Long> repository;
    private final String resource;

    protected CrudService(JpaRepository<E, Long> repository, String resource) {
        this.repository = repository;
        this.resource = resource;
    }

    public List<O> list() {
        return repository.findAll(Sort.by("id")).stream().map(this::view).toList();
    }

    public O get(Long id) {
        return view(find(id));
    }

    @Transactional
    public O create(I input) {
        E entity = newEntity();
        apply(entity, input);
        return view(repository.save(entity));
    }

    @Transactional
    public O update(Long id, I input) {
        E entity = find(id);
        apply(entity, input);
        return view(entity);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    protected E find(Long id) {
        return Lookup.require(repository, id, resource);
    }

    protected abstract E newEntity();

    protected abstract void apply(E entity, I input);

    protected abstract O view(E entity);
}
