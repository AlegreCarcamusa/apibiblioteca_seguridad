package org.example.apibibliotecaseguridad.entities;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import lombok.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "ejemplares")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIdentityInfo(//para que no me genere el bucle infinito de atributos de centros y en centros atributos de aulas en el postman
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property = "id"
)
public class Ejemplar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descripcion;

    @Column(nullable = false)//indica que la columna no puede ser null
    @NotNull(message = "El campo 'disponible' es obligatorio")//mensaje de validacion
    private Boolean disponible;

    @ManyToOne//muchos ejemplares pueden pertenecer a un mismo libro
    //definir clave foranea hacia la tabla libros
    //un ejemplar no puede existir si no existe su libor
    @JoinColumn(name = "libro_id", nullable = false)
    private Libro libro;
}