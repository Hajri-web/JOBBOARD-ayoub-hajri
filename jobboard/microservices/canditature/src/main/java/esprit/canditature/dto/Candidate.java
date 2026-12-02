package esprit.canditature.dto;

/** DTO distant : candidat renvoyé par GET /mic1/candidates/{id} (service CANDIDAT). */
public record Candidate(Long id, String firstname, String lastname, String email, Address address) {
}
