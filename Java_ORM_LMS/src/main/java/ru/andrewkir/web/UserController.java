package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.UserInput;
import ru.andrewkir.api.CatalogDtos.UserView;
import ru.andrewkir.entity.User;
import ru.andrewkir.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController extends CrudController<User, UserInput, UserView> {
    public UserController(UserService service) {
        super(service, UserView::id);
    }
}
