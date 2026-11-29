package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
