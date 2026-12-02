package esprit.canditature.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Candidature (identifiants seulement, sans appel aux autres services)")
public record ApplicationResponse(

        @Schema(example = "7") Long id,
        @Schema(example = "1") Long candidateId,
        @Schema(example = "3") Long jobId,
        @Schema(example = "Profil Java / Spring") String motivation,
        @Schema(type = "string", format = "date") LocalDate applicationDate
) {
}
