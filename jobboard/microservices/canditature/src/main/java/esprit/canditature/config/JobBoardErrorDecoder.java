package esprit.canditature.config;

import esprit.canditature.exception.RemoteResourceNotFoundException;
import feign.Response;
import feign.codec.ErrorDecoder;
import org.springframework.stereotype.Component;

/**
 * Bonus : transforme les erreurs distantes en exceptions métier.
 * Un bean ErrorDecoder s'applique à tous les clients Feign.
 */
@Component
public class JobBoardErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaut = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        if (response.status() == 404) {
            String ressource = methodKey.startsWith("CandidatClient") ? "Candidat"
                    : methodKey.startsWith("JobClient") ? "Offre (job)"
                    : "Ressource distante";
            return new RemoteResourceNotFoundException(ressource + " introuvable");
        }
        return defaut.decode(methodKey, response);
    }
}
