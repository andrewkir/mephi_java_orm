package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.UserInput;
import ru.andrewkir.api.CatalogDtos.UserView;
import ru.andrewkir.entity.User;
import ru.andrewkir.repository.UserRepository;

import java.util.Locale;

@Service
public class UserService extends CrudService<User, UserInput, UserView> {
    public UserService(UserRepository userRepository) {
        super(userRepository, "User");
    }

    @Override
    protected User newEntity() {
        return new User();
    }

    @Override
    protected void apply(User entity, UserInput input) {
        entity.setUsername(input.username().strip().toLowerCase(Locale.ROOT));
        entity.setEmail(input.email().strip().toLowerCase(Locale.ROOT));
        if (entity.getId() != null && entity.getRole() != input.role()) {
            throw ApiException.conflict("Role is fixed after registration");
        }
        entity.setRole(input.role());
    }

    @Override
    protected UserView view(User entity) {
        return new UserView(entity.getId(), entity.getUsername(),
                entity.getEmail(),
                entity.getRole());
    }
}
