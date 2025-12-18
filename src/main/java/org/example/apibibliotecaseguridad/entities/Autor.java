package org.example.apibibliotecaseguridad.entities;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "autores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIdentityInfo(//para que no me genere el bucle infinito de atributos de centros y en centros atributos de aulas en el postman
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id"
)
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)//indica que la columna no puede ser null
    @NotNull(message = "El nombre del autor es obligatorio")//mensaje de validacion
    @Size(min = 3, message = "El nombre debe tener al menos 3 caracteres")//no permite nombres cortos
    private String nombre;

    // relacion muchos a muchos con libro - mappedby indica que la relacion la controla libro y que no se crea tabla intermedia
    @ManyToMany(mappedBy = "autores")
    private Set<Libro> libros = new HashSet<>();//se inicializa para evitar nullpointerexception
}