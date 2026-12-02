package esprit.canditature.exception;

/** La demande contredit l'état actuel (job fermé, double candidature) -> 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
