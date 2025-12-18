package org.example.apibibliotecaseguridad.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
//clase auxiliar dto para los resumenes d ela consulta personalizada del repository
public class LibroYNumEjemplaresDTO {

    private Long id;
    private String titulo;
    private String isbn;
    private LocalDate fechaPublicacion;
    private Long numEjemplares;

}