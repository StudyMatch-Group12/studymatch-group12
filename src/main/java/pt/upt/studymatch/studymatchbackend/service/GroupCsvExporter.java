package pt.upt.studymatch.studymatchbackend.service;

import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import pt.upt.studymatch.studymatchbackend.dto.GroupGenerationDtos.GenerationResponse;

@Service
public class GroupCsvExporter {
    public byte[] export(GenerationResponse generation) {
        StringBuilder csv = new StringBuilder("\uFEFFatividade,grupo,numero_estudante,nome\r\n");
        for (var group : generation.groups()) {
            for (var student : group.members()) {
                csv.append(cell(generation.contextName())).append(',')
                    .append(group.number()).append(',')
                    .append(cell(student.studentNumber())).append(',')
                    .append(cell(student.name())).append("\r\n");
            }
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String cell(String value) {
        String safe = value == null ? "" : value;
        String firstContent = safe.stripLeading();
        if (!firstContent.isEmpty() && "=+-@".indexOf(firstContent.charAt(0)) >= 0) {
            safe = "'" + safe;
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
