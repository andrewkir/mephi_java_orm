package ru.andrewkir.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ru.andrewkir.entity.BaseEntity;
import ru.andrewkir.service.CrudService;

import java.util.List;
import java.util.function.Function;

public abstract class CrudController<E extends BaseEntity, I, O> {
    private final CrudService<E, I, O> service;
    private final Function<O, Long> id;

    protected CrudController(CrudService<E, I, O> service, Function<O, Long> id) {
        this.service = service;
        this.id = id;
    }

    @GetMapping
    public List<O> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public O get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<O> create(@Valid @RequestBody I input) {
        O created = service.create(input);
        var uri = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(id.apply(created)).toUri();
        return ResponseEntity.created(uri).body(created);
    }

    @PutMapping("/{id}")
    public O update(@PathVariable Long id, @Valid @RequestBody I input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
