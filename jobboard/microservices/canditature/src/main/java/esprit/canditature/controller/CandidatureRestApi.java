package esprit.canditature.controller;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.JobDto;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints de démonstration : appel direct de candidat et de job par OpenFeign. */
@RestController
@RequestMapping("/mic3/candidature")
@Tag(name = "Demo Feign", description = "Appels de démonstration vers CANDIDAT et JOB")
public class CandidatureRestApi {

    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public CandidatureRestApi(CandidatClient candidatClient, JobClient jobClient) {
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello Im microservice 3!";
    }

    @GetMapping("/candidat/{id}")
    public Candidate getCandidat(@PathVariable("id") Long id) {
        return candidatClient.findById(id);
    }

    @GetMapping("/job/{id}")
    public JobDto getJob(@PathVariable("id") Long id) {
        return jobClient.findById(id);
    }
}
