package esprit.canditature.repository;

import esprit.canditature.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByCandidateIdAndJobId(Long candidateId, Long jobId);

    List<Application> findAllByCandidateIdAndJobId(Long candidateId, Long jobId);

    List<Application> findAllByCandidateId(Long candidateId);

    List<Application> findAllByJobId(Long jobId);
}
