package pt.upt.studymatch.studymatchbackend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RegistoEstudanteRequest(
        String nome,
        String email,
        String password,
        String numeroEstudante,
        String curso
) {}
