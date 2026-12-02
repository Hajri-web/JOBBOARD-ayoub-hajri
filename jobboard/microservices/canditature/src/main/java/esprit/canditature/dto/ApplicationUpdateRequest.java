package esprit.canditature.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Champs modifiables d'une candidature (au moins un des deux)")
public record ApplicationUpdateRequest(

        @Schema(description = "Nouvelle motivation", example = "Nouvelle lettre de motivation")
        @Size(max = 1000, message = "motivation : 1000 caractères maximum")
        String motivation,

        @Schema(description = "Nouvelle date (pas dans le futur)", type = "string", format = "date")
        LocalDate applicationDate
) {
}
