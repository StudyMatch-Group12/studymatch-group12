package pt.upt.studymatch.studymatchbackend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pt.upt.studymatch.studymatchbackend.model.Estudante;
import pt.upt.studymatch.studymatchbackend.service.Controlo_Utilizador;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StudentErrorDisclosureTest {
    @Test
    void unexpectedRegistrationErrorDoesNotExposeDatabaseDetails() {
        var service = mock(Controlo_Utilizador.class);
        var student = new Estudante("Ana", "ana@upt.pt", "secret", "001", "EI");
        when(service.registarEstudante(student)).thenThrow(new IllegalStateException(
            "SQL insert into utilizador password=private-value jdbc:mysql://internal:3306"));
        var response = new EstudanteController(service).registarEstudante(student);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Erro interno no servidor.", response.getBody());
    }
}
