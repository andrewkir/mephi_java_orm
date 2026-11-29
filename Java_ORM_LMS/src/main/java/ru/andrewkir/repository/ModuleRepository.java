package ru.andrewkir.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.andrewkir.entity.Module;


public interface ModuleRepository extends JpaRepository<Module, Long> {
}
