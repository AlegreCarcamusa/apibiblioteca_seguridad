package org.example.apibibliotecaseguridad.controllers;


import org.example.apibibliotecaseguridad.entities.Ejemplar;
import org.example.apibibliotecaseguridad.repositories.EjemplarRepository;
import org.example.apibibliotecaseguridad.repositories.LibroRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class EjemplarController {

    private final EjemplarRepository ejemplarRepository;
    private final LibroRepository libroRepository;

    public EjemplarController(EjemplarRepository ejemplarRepository,
                              LibroRepository libroRepository) {
        this.ejemplarRepository = ejemplarRepository;
        this.libroRepository = libroRepository;
    }

    //listar todos
    @GetMapping("/ejemplares")
    public List<Ejemplar> listar() {
        return ejemplarRepository.findAll();
    }

    //listar por id
    @GetMapping("/ejemplares/{id}")
    public ResponseEntity<Ejemplar> obtenerPorId(@PathVariable Long id) {
        return ejemplarRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    //crear
    @PostMapping("/ejemplares")
    public ResponseEntity<Ejemplar> crear(@RequestBody Ejemplar ejemplar) {

        if (ejemplar.getLibro() == null ||
                !libroRepository.existsById(ejemplar.getLibro().getId())) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(ejemplarRepository.save(ejemplar));
    }

    //eliminar
    @DeleteMapping("/ejemplares/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!ejemplarRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        ejemplarRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}