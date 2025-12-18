package org.example.apibibliotecaseguridad.repositories;

import org.example.apibibliotecaseguridad.entities.Ejemplar;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EjemplarRepository extends JpaRepository<Ejemplar, Long> {
}