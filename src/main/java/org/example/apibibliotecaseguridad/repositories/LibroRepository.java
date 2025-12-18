package org.example.apibibliotecaseguridad.repositories;

import org.example.apibibliotecaseguridad.dto.LibroYNumEjemplaresDTO;
import org.example.apibibliotecaseguridad.entities.Libro;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import java.time.LocalDate;
import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {


    //consultas derivadas
    //obtener todos los libros que en su  titulo tengan una cadena ignorando mayusculas
    Page<Libro> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);

    //obtener todos los libros publicados en una fecha exacta
    Page<Libro> findByFechaPublicacion(LocalDate fecha, Pageable pageable);

    //contar libros publicados antes de un año concreto
    @Query("SELECT COUNT(l) FROM Libro l WHERE l.fechaPublicacion < :fecha")
    Long countByFechaPublicacionBefore(@Param("fecha") LocalDate fecha);

    //consulta JPQL porque trabaja con ENTIDADES y ATRIBUTOS no con tablas
    //se instancia directamente el dto usando su constructor y el orden de los parametros debe coincidir con el construstor del dto
    //libro es la entidad y no la tabla, se usa left join para qu elos libros sin ejemplares aparezcan
    //al usar count es obligatorio agrupar por el resto de campos seleccionados
    //devuelve una lista de dtos no de entidades, cada dto contiene los datos basicos del libro y el numero de ejemplares
    @Query("SELECT new org.example.apibibliotecaseguridad.dto.LibroYNumEjemplaresDTO(" +
            "l.id, l.titulo, l.isbn, l.fechaPublicacion, COUNT(e)) " +
            "FROM Libro l LEFT JOIN l.ejemplares e " +
            "GROUP BY l.id, l.titulo, l.isbn, l.fechaPublicacion")
    List<LibroYNumEjemplaresDTO> findLibroConNumEjemplares();

}