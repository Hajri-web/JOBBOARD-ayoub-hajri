package esprit.canditature.exception;

import feign.FeignException;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Erreurs au format RFC 7807 (application/problem+json), comme candidat et job.
 * 409 et 400 = décisions métier de candidature ; 404 distant, 502 et 503 = ce qui s'est passé chez un autre service.
 * Spring choisit le gestionnaire le plus spécifique : DecodeException et RetryableException passent avant FeignException.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---------- décisions locales ----------

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Ressource introuvable", ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        return problem(HttpStatus.CONFLICT, "Conflit", ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ProblemDetail handleBadRequest(BadRequestException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Requête invalide", ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegrity(DataIntegrityViolationException ex) {
        // filet de sécurité : la contrainte d'unicité (candidateId, jobId) a bloqué un doublon concurrent
        return problem(HttpStatus.CONFLICT, "Conflit", "L'opération viole une contrainte de la base");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Validation échouée", "Un ou plusieurs champs sont invalides");
        pd.setProperty("errors", errors);
        return pd;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Requête mal formée",
                "Corps absent, JSON invalide ou date au mauvais format (attendu : yyyy-MM-dd)");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Paramètre invalide",
                "Le paramètre '" + ex.getName() + "' a une valeur invalide : " + ex.getValue());
    }

    // ---------- erreurs distantes ----------

    @ExceptionHandler(RemoteResourceNotFoundException.class)
    public ProblemDetail handleRemoteNotFound(RemoteResourceNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Ressource distante introuvable", ex.getMessage());
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ProblemDetail handleFeignNotFound(FeignException.NotFound ex) {
        // normalement déjà converti par JobBoardErrorDecoder ; gardé comme filet de sécurité
        return problem(HttpStatus.NOT_FOUND, "Ressource distante introuvable", "Ressource distante introuvable");
    }

    @ExceptionHandler(DecodeException.class)
    public ProblemDetail handleDecode(DecodeException ex) {
        return problem(HttpStatus.BAD_GATEWAY, "Réponse illisible",
                "Le service distant a répondu un JSON que le DTO ne sait pas lire");
    }

    @ExceptionHandler(RetryableException.class)
    public ProblemDetail handleRetryable(RetryableException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Service indisponible",
                "Service distant injoignable (arrêté ou connexion refusée)");
    }

    // le plus général : après les autres
    @ExceptionHandler(FeignException.class)
    public ProblemDetail handleFeign(FeignException ex) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Service indisponible",
                "Service distant indisponible (absent d'Eureka ou en erreur)");
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        return pd;
    }
}
