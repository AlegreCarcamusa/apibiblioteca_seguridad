package org.example.apibibliotecaseguridad.entities;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "libros")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIdentityInfo(//para que no me genere el bucle infinito de atributos de centros y en centros atributos de aulas en el postman
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id"
)
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotNull(message = "El título es obligatorio")
    @Size(min = 3, message = "El título debe tener al menos 3 caracteres")
    private String titulo;

    @Column(nullable = false, unique = true)
    @NotNull(message = "El ISBN es obligatorio")
    private String isbn;

    @Column(nullable = false)
    @NotNull(message = "La fecha de publicación es obligatoria")
    private LocalDate fechaPublicacion;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    //relacion muchos a muchos entre libro y autor
    @ManyToMany
    @JoinTable(
            //tabla intermedia
            name = "libro_autor",
            //columna que referencia al libro en la tabla intermedia
            joinColumns = @JoinColumn(name = "libro_id"),
            //columna que referencia al autor en la tabla intermedia
            inverseJoinColumns = @JoinColumn(name = "autor_id")
    )
    //un libro puede tener varios autores
    private Set<Autor> autores = new HashSet<>();

    //relacion uno a muchos un libro puede tener muchos ejemplares
    // mappedBy indica que la clave foranea esta en la tabla ejemplar
    // cascade = ALL permite que al guardar o borrar un libro se guarden o borren automaticmaente sus ejemplares
    @OneToMany(mappedBy = "libro", cascade = CascadeType.ALL)
    private List<Ejemplar> ejemplares = new ArrayList<>();

    //metodo que se ejecuta automaticamente antes de insertar el libro y asi obtenemos la fecha de creacion
    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
    }
}