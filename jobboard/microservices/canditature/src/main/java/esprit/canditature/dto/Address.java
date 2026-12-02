package esprit.canditature.dto;

/** DTO distant : adresse renvoyée par le service CANDIDAT (mêmes clés que le JSON). */
public record Address(Long id, String street, String houseNumber, String zipCode, Long candidateId) {
}
