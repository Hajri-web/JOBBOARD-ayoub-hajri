package esprit.canditature;

import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.JobDto;
import esprit.canditature.exception.RemoteResourceNotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests des règles métier : candidat et job sont simulés (pas besoin d'Eureka ni des autres services). */
@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class ApplicationApiTest {

    private static final String URL = "/mic3/candidature/applications";

    @Autowired
    MockMvc mvc;

    @Autowired
    ApplicationRepository repository;

    @MockBean
    CandidatClient candidatClient;

    @MockBean
    JobClient jobClient;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        when(candidatClient.findById(1L))
                .thenReturn(new Candidate(1L, "Badia", "Abouhdid", "badia@example.com", null));
        when(candidatClient.findById(99L))
                .thenThrow(new RemoteResourceNotFoundException("Candidat introuvable"));
        when(jobClient.findById(3L))
                .thenReturn(new JobDto(3L, "Java Developer", "Spring Boot", true, LocalDate.now(), null));
        when(jobClient.findById(4L))
                .thenReturn(new JobDto(4L, "Data Engineer", "Pipelines", false, LocalDate.now(), null));
        when(jobClient.findById(98L))
                .thenThrow(new RemoteResourceNotFoundException("Offre (job) introuvable"));
    }

    private ResultActions postApplication(long candidateId, long jobId, String extra) throws Exception {
        String json = "{\"candidateId\":" + candidateId + ",\"jobId\":" + jobId
                + ",\"motivation\":\"Profil Java / Spring\"" + extra + "}";
        return mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void postuler_avec_candidat_et_job_existants_renvoie_201() throws Exception {
        postApplication(1, 3, "")
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.candidateId").value(1))
                .andExpect(jsonPath("$.jobId").value(3));
    }

    @Test
    void postuler_deux_fois_au_meme_job_renvoie_409() throws Exception {
        postApplication(1, 3, "").andExpect(status().isCreated());
        postApplication(1, 3, "").andExpect(status().isConflict());
    }

    @Test
    void postuler_a_un_job_ferme_renvoie_409() throws Exception {
        postApplication(1, 4, "").andExpect(status().isConflict());
    }

    @Test
    void candidat_inexistant_renvoie_404() throws Exception {
        postApplication(99, 3, "").andExpect(status().isNotFound());
    }

    @Test
    void job_inexistant_renvoie_404() throws Exception {
        postApplication(1, 98, "").andExpect(status().isNotFound());
    }

    @Test
    void date_future_renvoie_400() throws Exception {
        String future = ",\"applicationDate\":\"" + LocalDate.now().plusDays(1) + "\"";
        postApplication(1, 3, future).andExpect(status().isBadRequest());
    }

    @Test
    void motivation_vide_renvoie_400() throws Exception {
        String json = "{\"candidateId\":1,\"jobId\":3,\"motivation\":\"\"}";
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void detail_enrichi_contient_candidat_et_job() throws Exception {
        postApplication(1, 3, "").andExpect(status().isCreated());
        Long id = repository.findAll().get(0).getId();

        mvc.perform(get(URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidate.firstname").value("Badia"))
                .andExpect(jsonPath("$.job.name").value("Java Developer"));
    }
}
