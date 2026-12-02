package esprit.canditature.repository;

import esprit.canditature.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    List<Application> findByCandidateIdOrderById(Long candidateId);

    List<Application> findByJobIdOrderById(Long jobId);

    List<Application> findByCandidateIdAndJobIdOrderById(Long candidateId, Long jobId);

    List<Application> findAllByOrderById();
}
