package esprit.canditature.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Candidature : des identifiants, pas des relations JPA.
 * Candidate et Job vivent dans les bases de candidat et de job ; aucune clé étrangère ne protège
 * la cohérence, c'est le service métier qui vérifie leur existence (appels Feign).
 */
@Entity
@Table(name = "application",
        uniqueConstraints = @UniqueConstraint(name = "uk_application_candidate_job",
                columnNames = {"candidate_id", "job_id"}))
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId; // pas de @ManyToOne

    @Column(name = "job_id", nullable = false)
    private Long jobId; // pas de @ManyToOne

    @Column(nullable = false, length = 1000)
    private String motivation;

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;

    public Application() {
    }

    public Application(Long candidateId, Long jobId, String motivation, LocalDate applicationDate) {
        this.candidateId = candidateId;
        this.jobId = jobId;
        this.motivation = motivation;
        this.applicationDate = applicationDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }

    public Long getJobId() { return jobId; }
    public void setJobId(Long jobId) { this.jobId = jobId; }

    public String getMotivation() { return motivation; }
    public void setMotivation(String motivation) { this.motivation = motivation; }

    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }
}
