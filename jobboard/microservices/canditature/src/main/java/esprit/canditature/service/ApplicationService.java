package esprit.canditature.service;

import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Pas de @Transactional sur la classe : on ne garde pas une transaction ouverte pendant des appels réseau.
 * Chaque appel au repository a sa propre transaction.
 */
@Service
public class ApplicationService {

    private final ApplicationRepository repository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository repository, CandidatClient candidatClient, JobClient jobClient) {
        this.repository = repository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    /** Liste : identifiants seulement (enrichir chaque ligne coûterait 2 appels x N candidatures). */
    public List<ApplicationResponse> findAll(Long candidateId, Long jobId) {
        List<Application> list;
        if (candidateId != null && jobId != null) {
            list = repository.findByCandidateIdAndJobIdOrderById(candidateId, jobId);
        } else if (candidateId != null) {
            list = repository.findByCandidateIdOrderById(candidateId);
        } else if (jobId != null) {
            list = repository.findByJobIdOrderById(jobId);
        } else {
            list = repository.findAllByOrderById();
        }
        return list.stream().map(ApplicationService::toResponse).toList();
    }

    /** Détail : une seule candidature, donc 2 appels Feign acceptables pour une vue complète. */
    public ApplicationDetailResponse findDetail(Long id) {
        Application application = get(id);
        Candidate candidate = candidatClient.findById(application.getCandidateId());
        JobDto job = jobClient.findById(application.getJobId());
        return new ApplicationDetailResponse(application.getId(), application.getMotivation(),
                application.getApplicationDate(), candidate, job);
    }

    /** Postuler à un job : règles locales peu coûteuses d'abord (5, puis 4), puis appels distants (1, 2, 3). */
    public ApplicationResponse create(ApplicationRequest request) {
        LocalDate date = request.applicationDate() != null ? request.applicationDate() : LocalDate.now();

        // Règle 5 : date non future -> 400
        checkNotFuture(date);

        // Règle 4 : une seule candidature par couple (candidat, job) -> 409
        if (repository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw new ConflictException("Ce candidat a déjà postulé à cette offre");
        }

        // Règle 1 : le candidat existe -> sinon 404 (RemoteResourceNotFoundException via l'ErrorDecoder)
        candidatClient.findById(request.candidateId());

        // Règle 2 : le job existe -> sinon 404
        JobDto job = jobClient.findById(request.jobId());

        // Règle 3 : le job est disponible -> sinon 409
        if (!job.available()) {
            throw new ConflictException("Cette offre n'est plus disponible");
        }

        Application saved = repository.save(
                new Application(request.candidateId(), request.jobId(), request.motivation(), date));
        return toResponse(saved);
    }

    public ApplicationResponse update(Long id, ApplicationUpdateRequest request) {
        Application application = get(id);
        if (request.motivation() == null && request.applicationDate() == null) {
            throw new BadRequestException("Rien à modifier : fournir motivation et/ou applicationDate");
        }
        if (request.motivation() != null) {
            if (request.motivation().isBlank()) {
                throw new BadRequestException("motivation ne peut pas être vide");
            }
            application.setMotivation(request.motivation());
        }
        if (request.applicationDate() != null) {
            checkNotFuture(request.applicationDate());
            application.setApplicationDate(request.applicationDate());
        }
        return toResponse(repository.save(application));
    }

    public void delete(Long id) {
        repository.delete(get(id));
    }

    private Application get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature " + id + " introuvable"));
    }

    private static void checkNotFuture(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new BadRequestException("applicationDate ne peut pas être dans le futur");
        }
    }

    private static ApplicationResponse toResponse(Application a) {
        return new ApplicationResponse(a.getId(), a.getCandidateId(), a.getJobId(),
                a.getMotivation(), a.getApplicationDate());
    }
}
