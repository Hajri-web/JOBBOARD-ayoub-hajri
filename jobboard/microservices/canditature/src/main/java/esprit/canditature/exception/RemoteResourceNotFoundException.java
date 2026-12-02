package esprit.canditature.exception;

/** Le service distant (CANDIDAT ou JOB) a répondu 404 -> 404 côté candidature. */
public class RemoteResourceNotFoundException extends RuntimeException {
    public RemoteResourceNotFoundException(String message) {
        super(message);
    }
}
