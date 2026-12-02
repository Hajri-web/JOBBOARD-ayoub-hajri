package esprit.canditature.exception;

/** Ressource LOCALE introuvable (une candidature) -> 404. */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
