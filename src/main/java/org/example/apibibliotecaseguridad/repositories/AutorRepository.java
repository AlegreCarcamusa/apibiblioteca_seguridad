package org.example.apibibliotecaseguridad.repositories;

import org.example.apibibliotecaseguridad.entities.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorRepository extends JpaRepository<Autor, Long> {
}
