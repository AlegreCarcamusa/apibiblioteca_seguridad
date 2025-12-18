package org.example.apibibliotecaseguridad.controllers;


import org.example.apibibliotecaseguridad.entities.Autor;
import org.example.apibibliotecaseguridad.repositories.AutorRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AutorController {

    private final AutorRepository autorRepository;

    public AutorController(AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
    }

    //listar todos
    @GetMapping("/autores")
    public List<Autor> listar() {
        return autorRepository.findAll();
    }

    //listar por id
    @GetMapping("/autores/{id}")
    public ResponseEntity<Autor> obtenerPorId(@PathVariable Long id) {
        return autorRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    //crear
    @PostMapping("/autores")
    public Autor crear(@RequestBody Autor autor) {
        return autorRepository.save(autor);
    }

    //eliminar
    @DeleteMapping("/autores/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!autorRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        autorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}