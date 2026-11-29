package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.Profile;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
}
