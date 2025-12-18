package org.example.apibibliotecaseguridad.dto;

import java.util.List;

public record UsuarioPerfilDTO(
        Long id,
        String email,
        List<String> roles
) {}