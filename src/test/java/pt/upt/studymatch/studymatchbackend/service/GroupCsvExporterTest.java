package pt.upt.studymatch.studymatchbackend.service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import pt.upt.studymatch.studymatchbackend.dto.GroupGenerationDtos.*;
import static org.junit.jupiter.api.Assertions.*;

class GroupCsvExporterTest {
    @Test void quotesUnicodeAndFormulaCells() {
        var generation = new GenerationResponse(1L, 2L, "Projeto, Á", LocalDateTime.now(), List.of(
                new GroupResponse(1, List.of(new StudentResponse(3L, "=Ana \"A\"", "001", "EI")), null, null, List.of())));
        String csv = new String(new GroupCsvExporter().export(generation), StandardCharsets.UTF_8);
        assertTrue(csv.startsWith("\uFEFFatividade,grupo,numero_estudante,nome\r\n"));
        assertTrue(csv.contains("\"Projeto, Á\",1,\"001\",\"'=Ana \"\"A\"\"\"\r\n"));
    }

    @Test void emptyGenerationHasOnlyHeader() {
        var generation = new GenerationResponse(1L, 2L, "Vazio", LocalDateTime.now(), List.of());
        assertEquals("\uFEFFatividade,grupo,numero_estudante,nome\r\n",
            new String(new GroupCsvExporter().export(generation), StandardCharsets.UTF_8));
    }

    @Test void neutralizesFormulasAfterLeadingWhitespace() {
        var generation = new GenerationResponse(1L, 2L, "  =Atividade", LocalDateTime.now(), List.of(
                new GroupResponse(1, List.of(new StudentResponse(3L, "\t@Nome", "  +001", "EI")), null, null, List.of())));
        String csv = new String(new GroupCsvExporter().export(generation), StandardCharsets.UTF_8);
        assertTrue(csv.contains("\"'  =Atividade\""));
        assertTrue(csv.contains("\"'  +001\""));
        assertTrue(csv.contains("\"'\t@Nome\""));
    }

    @Test void ignoresGroupIndicators() {
        var generation = new GenerationResponse(1L, 2L, "Projeto", LocalDateTime.now(), List.of(
                new GroupResponse(1, List.of(new StudentResponse(3L, "Ana", "001", "EI")), 3.5, 1.0, List.of(7L))));
        String csv = new String(new GroupCsvExporter().export(generation), StandardCharsets.UTF_8);
        assertEquals("\uFEFFatividade,grupo,numero_estudante,nome\r\n\"Projeto\",1,\"001\",\"Ana\"\r\n", csv);
    }
}
