package org.example.apibibliotecaseguridad.controllers;
import org.example.apibibliotecaseguridad.dto.LibroYNumEjemplaresDTO;
import org.example.apibibliotecaseguridad.entities.Autor;
import org.example.apibibliotecaseguridad.entities.Ejemplar;
import org.example.apibibliotecaseguridad.entities.Libro;
import org.example.apibibliotecaseguridad.repositories.AutorRepository;
import org.example.apibibliotecaseguridad.repositories.EjemplarRepository;
import org.example.apibibliotecaseguridad.repositories.LibroRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*")//para poder ejecutarlo como file:// y desde apache si no no me funciona
@RestController
public class LibroController {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final EjemplarRepository ejemplarRepository;

    public LibroController(LibroRepository libroRepository,
                           AutorRepository autorRepository,
                           EjemplarRepository ejemplarRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.ejemplarRepository = ejemplarRepository;
    }

    /*-----------------------------------------------------------------------------------------------------------------------
    GET /libros (listar libros paginados y ordenados. Se incluirán autores y ejemplares)

    GET /libros?titulo={titulo} (busca los libros por título. Utilizar la consulta por nombre creada anteriormente)

    GET /libros?fecha={fecha} (buscar libros por una fecha. Utilizar la consulta por nombre creada anteriormente)
     */
    @GetMapping("/libros")
    public Page<Libro> listarLibros(
            // numero de pagina, sii no se pasa se usa la primera pagina
            @RequestParam(defaultValue = "0") int page,
            //numero de elementos por pagina
            @RequestParam(defaultValue = "5") int size,
            //se ordena por titulo
            @RequestParam(defaultValue = "titulo") String sort,
            //orden ascendente
            @RequestParam(defaultValue = "asc") String direction,
            //parametros opcionales para utilizarlos en la busqueda por titulo o por fecha
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) LocalDate fecha
    ) {

        //se construye el objeto sort para ordenar, si indicamos que sea descendente lo hará asi si no lo hara asc por defecto
        Sort orden = direction.equalsIgnoreCase("desc")
                ? Sort.by(sort).descending()
                : Sort.by(sort).ascending();

        //se crea el objeto pagerequest que encapsula la pagina solicitada, el tamaño de pagina y el critero de ordenacion
        PageRequest pageable = PageRequest.of(page, size, orden);

        //si el parametro titulo existe en la url, se ejecuta la consulta de buscar por titulo  y se devuelve el resultado paginado
        if (titulo != null) {
            return libroRepository.findByTituloContainingIgnoreCase(titulo, pageable);
        }

        //si el parametro fecha existe en la url se ejecuta la consulta de buscar por fecha
        if (fecha != null) {
            return libroRepository.findByFechaPublicacion(fecha, pageable);
        }

        //si no se ha indicado ninguno de los dos parametros de justo arriba, se devuelven todos los libros disponibles aplicando paginacion y orden
        return libroRepository.findAll(pageable);
    }

    /*-----------------------------------------------------------------------------------------------------------------------
      GET /libros/resumen (listar libros usando el LibroYNumEjemplaresDTO)
     */
    @GetMapping("/libros/resumen")
    public List<LibroYNumEjemplaresDTO> resumenLibros() {
        return libroRepository.findLibroConNumEjemplares();
    }

    /*-----------------------------------------------------------------------------------------------------------------------
    POST /libros (crear un nuevo libro)
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/libros")
    public Libro crearLibro(@RequestBody Libro libro) {
        return libroRepository.save(libro);
    }

    /*-----------------------------------------------------------------------------------------------------------------------
    GET /libros/{id} (obtener libro por Id)
     */
    @GetMapping("/libros/{id}")
    public ResponseEntity<Libro> obtenerPorId(@PathVariable Long id) {
        return libroRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /*-----------------------------------------------------------------------------------------------------------------------
    DELETE /libros/{id} (borra un libro por Id)
      */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/libros/{id}")
    public ResponseEntity<Void> borrarLibro(@PathVariable Long id) {
        if (!libroRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        libroRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /*-----------------------------------------------------------------------------------------------------------------------
    POST /libros/{id}/autor/{id} (añade un autor a un libro)
     */
    @PostMapping("/libros/{libroId}/autor/{autorId}")
    public ResponseEntity<Libro> añadirAutor(
            @PathVariable Long libroId,
            @PathVariable Long autorId) {

        Libro libro = libroRepository.findById(libroId).orElse(null);
        Autor autor = autorRepository.findById(autorId).orElse(null);

        if (libro == null || autor == null) {
            return ResponseEntity.notFound().build();
        }

        libro.getAutores().add(autor);
        return ResponseEntity.ok(libroRepository.save(libro));
    }

    /*-----------------------------------------------------------------------------------------------------------------------
    DELETE /libros/{id}/autor/{id} (quita un autor de un libro)
     */
    @DeleteMapping("/libros/{libroId}/autor/{autorId}")
    public ResponseEntity<Libro> quitarAutor(
            @PathVariable Long libroId,
            @PathVariable Long autorId) {

        Libro libro = libroRepository.findById(libroId).orElse(null);
        Autor autor = autorRepository.findById(autorId).orElse(null);

        if (libro == null || autor == null) {
            return ResponseEntity.notFound().build();
        }

        libro.getAutores().remove(autor);
        return ResponseEntity.ok(libroRepository.save(libro));
    }

    /*-----------------------------------------------------------------------------------------------------------------------
    POST /libros/{id}/ejemplares (CREA y añade un ejemplar al libro con id pasado)
     */
    @PostMapping("/libros/{libroId}/ejemplares")
    public ResponseEntity<Ejemplar> crearEjemplar(
            @PathVariable Long libroId,
            @RequestBody Ejemplar ejemplar) {

        Libro libro = libroRepository.findById(libroId).orElse(null);

        if (libro == null) {
            return ResponseEntity.notFound().build();
        }

        ejemplar.setLibro(libro);
        return ResponseEntity.ok(ejemplarRepository.save(ejemplar));
    }

    /*-----------------------------------------------------------------------------------------------------------------------
    DELETE /libros/{id}/ejemplares/{id} (quita y BORRA un ejemplar de un libro)
     */
    @DeleteMapping("/libros/{libroId}/ejemplares/{ejemplarId}")
    public ResponseEntity<Void> borrarEjemplar(
            @PathVariable Long libroId,
            @PathVariable Long ejemplarId) {

        Ejemplar ejemplar = ejemplarRepository.findById(ejemplarId).orElse(null);

        if (ejemplar == null ||
                !ejemplar.getLibro().getId().equals(libroId)) {
            return ResponseEntity.notFound().build();
        }

        ejemplarRepository.delete(ejemplar);
        return ResponseEntity.noContent().build();
    }
}