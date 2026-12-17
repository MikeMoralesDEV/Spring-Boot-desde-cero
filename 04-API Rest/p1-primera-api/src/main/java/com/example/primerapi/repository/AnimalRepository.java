package com.example.primerapi.repository;

import com.example.primerapi.model.Animal;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data implementa las operaciones habituales sin escribir SQL aquí.
public interface AnimalRepository extends JpaRepository<Animal, Long> {
}
