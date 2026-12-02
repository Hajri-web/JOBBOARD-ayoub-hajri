package esprit.canditature.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Données pour postuler à une offre")
public record ApplicationRequest(

        @Schema(description = "Id d'un candidat du service CANDIDAT", example = "1")
        @NotNull(message = "candidateId est obligatoire")
        Long candidateId,

        @Schema(description = "Id d'une offre du service JOB", example = "1")
        @NotNull(message = "jobId est obligatoire")
        Long jobId,

        @Schema(description = "Lettre de motivation (obligatoire)", example = "Profil Java / Spring, motivé par vos microservices")
        @NotBlank(message = "motivation est obligatoire")
        @Size(max = 1000, message = "motivation : 1000 caractères maximum")
        String motivation,

        @Schema(description = "Facultative : date du jour par défaut, ne peut pas être dans le futur",
                type = "string", format = "date")
        LocalDate applicationDate
) {
}
