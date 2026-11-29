package ru.andrewkir.service;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.Role;
import ru.andrewkir.entity.User;

public final class Lookup {
    private Lookup() {
    }

    public static <E> E require(JpaRepository<E, Long> repository, Long id, String resource) {
        return repository.findById(id).orElseThrow(() -> ApiException.missing(resource, id));
    }

    static User withRole(User user, Role role) {
        if (user.getRole() != role) {
            throw ApiException.invalid("User " + user.getId() + " must have role " + role);
        }
        return user;
    }

    static void sameParent(Long currentId, Long requestedId, String parent) {
        if (currentId != null && !currentId.equals(requestedId)) {
            throw ApiException.invalid(parent + " cannot be changed");
        }
    }
}
