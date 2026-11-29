package ru.andrewkir.service;

import org.springframework.stereotype.Service;
import ru.andrewkir.api.CatalogDtos.ProfileInput;
import ru.andrewkir.api.CatalogDtos.ProfileView;
import ru.andrewkir.entity.Profile;
import ru.andrewkir.repository.ProfileRepository;
import ru.andrewkir.repository.UserRepository;

@Service
public class ProfileService extends CrudService<Profile, ProfileInput, ProfileView> {
    private final UserRepository userRepository;

    public ProfileService(ProfileRepository profileRepository,
            UserRepository userRepository) {
        super(profileRepository, "Profile");
        this.userRepository = userRepository;
    }

    @Override
    protected Profile newEntity() {
        return new Profile();
    }

    @Override
    protected void apply(Profile entity, ProfileInput input) {
        Lookup.sameParent(entity.getId() == null ? null : entity.getUser().getId(),
                input.userId(), "user");
        entity.setUser(Lookup.require(userRepository, input.userId(), "User"));
        entity.setFullName(input.fullName());
        entity.setBio(input.bio());
        entity.setAvatarUrl(input.avatarUrl());
    }

    @Override
    protected ProfileView view(Profile entity) {
        return new ProfileView(entity.getId(), entity.getUser().getId(),
                entity.getFullName(),
                entity.getBio(),
                entity.getAvatarUrl());
    }
}
