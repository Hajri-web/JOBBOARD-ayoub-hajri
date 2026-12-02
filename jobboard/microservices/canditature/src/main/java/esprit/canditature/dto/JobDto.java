package esprit.canditature.dto;

import java.time.LocalDate;

/** DTO distant : offre renvoyée par GET /api/jobs/{id} (service JOB). */
public record JobDto(Long id, String name, String description, boolean available,
                     LocalDate date, CategoryDto category) {
}
