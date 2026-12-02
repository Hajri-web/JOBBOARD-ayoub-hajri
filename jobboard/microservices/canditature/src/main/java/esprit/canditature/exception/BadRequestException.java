package esprit.canditature.exception;

/** Requête invalide du point de vue métier (date future...) -> 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
