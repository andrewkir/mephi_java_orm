package ru.andrewkir.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.function.Function;

final class CreatedResponse {
    private CreatedResponse() {
    }

    static <T> ResponseEntity<T> created(String path, T value, Function<T, Long> id) {
        var uri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api").path(path).path("/{id}").buildAndExpand(id.apply(value)).toUri();
        return ResponseEntity.created(uri).body(value);
    }
}
