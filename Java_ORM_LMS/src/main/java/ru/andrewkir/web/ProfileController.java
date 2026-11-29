package ru.andrewkir.web;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.andrewkir.api.CatalogDtos.ProfileInput;
import ru.andrewkir.api.CatalogDtos.ProfileView;
import ru.andrewkir.entity.Profile;
import ru.andrewkir.service.ProfileService;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController extends CrudController<Profile, ProfileInput, ProfileView> {
    public ProfileController(ProfileService service) {
        super(service, ProfileView::id);
    }
}
