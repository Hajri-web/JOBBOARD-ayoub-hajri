package esprit.canditature.controller;

import esprit.canditature.dto.*;
import esprit.canditature.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/mic3/candidature/applications")
@Tag(name = "Applications", description = "Postuler à une offre (vérifie candidat et job via OpenFeign)")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lister les candidatures", description = "Filtres optionnels candidateId et jobId. Identifiants seulement.")
    @ApiResponse(responseCode = "200", description = "Liste des candidatures")
    public List<ApplicationResponse> findAll(
            @Parameter(description = "Filtrer par candidat") @RequestParam(required = false) Long candidateId,
            @Parameter(description = "Filtrer par offre") @RequestParam(required = false) Long jobId) {
        return service.findAll(candidateId, jobId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Une candidature enrichie", description = "2 appels Feign : candidat (CANDIDAT) et job (JOB).")
    @ApiResponse(responseCode = "200", description = "Candidature avec candidat et job")
    @ApiResponse(responseCode = "404", description = "Candidature, candidat ou job introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "JSON distant illisible pour le DTO",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Service distant indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ApplicationDetailResponse findById(@Parameter(example = "1") @PathVariable Long id) {
        return service.findDetail(id);
    }

    @PostMapping
    @Operation(summary = "Postuler à un job", description = "Règles : date non future (400), pas de doublon (409), "
            + "candidat existant (404), job existant (404), job disponible (409).")
    @ApiResponse(responseCode = "201", description = "Candidature créée")
    @ApiResponse(responseCode = "400", description = "Entrée invalide ou date future",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Candidat ou job introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Doublon ou job indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "502", description = "JSON distant illisible pour le DTO",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Service distant indisponible",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier la motivation ou la date")
    @ApiResponse(responseCode = "200", description = "Candidature modifiée")
    @ApiResponse(responseCode = "400", description = "Entrée invalide ou date future",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Candidature introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ApplicationResponse update(@Parameter(example = "1") @PathVariable Long id,
                                      @Valid @RequestBody ApplicationUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Retirer une candidature")
    @ApiResponse(responseCode = "204", description = "Candidature supprimée")
    @ApiResponse(responseCode = "404", description = "Candidature introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(example = "1") @PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
