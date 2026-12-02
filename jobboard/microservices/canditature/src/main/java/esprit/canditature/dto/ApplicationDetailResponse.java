package esprit.canditature.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Candidature enrichie : base locale + service CANDIDAT + service JOB")
public record ApplicationDetailResponse(

        @Schema(example = "7") Long id,
        @Schema(example = "Profil Java / Spring") String motivation,
        @Schema(type = "string", format = "date") LocalDate applicationDate,
        Candidate candidate,
        JobDto job
) {
}
