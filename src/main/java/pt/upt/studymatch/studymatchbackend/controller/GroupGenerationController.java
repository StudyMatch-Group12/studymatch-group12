package pt.upt.studymatch.studymatchbackend.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.upt.studymatch.studymatchbackend.dto.GroupGenerationDtos.GenerationResponse;
import pt.upt.studymatch.studymatchbackend.service.GroupCsvExporter;
import pt.upt.studymatch.studymatchbackend.service.GroupGenerationService;

@RestController
public class GroupGenerationController {
    private final GroupGenerationService service;
    private final GroupCsvExporter exporter;

    public GroupGenerationController(
            GroupGenerationService service, GroupCsvExporter exporter) {
        this.service = service;
        this.exporter = exporter;
    }

    @PostMapping(
        "/api/grouping-contexts/{contextId}/generations"
    )
    @ResponseStatus(HttpStatus.CREATED)
    public GenerationResponse generate(
            @PathVariable Long contextId) {
        return service.generate(contextId);
    }

    @GetMapping(
        "/api/grouping-contexts/{contextId}/generations"
    )
    public List<GenerationResponse> list(
            @PathVariable Long contextId) {
        return service.list(contextId);
    }

    @GetMapping("/api/group-generations/{generationId}")
    public GenerationResponse get(
            @PathVariable Long generationId) {
        return service.get(generationId);
    }

    @GetMapping("/api/group-generations/{generationId}/csv")
    public ResponseEntity<byte[]> csv(@PathVariable Long generationId) {
        byte[] body = exporter.export(service.get(generationId));
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=groups-" + generationId + ".csv")
            .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
            .body(body);
    }
}
