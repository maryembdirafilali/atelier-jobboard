package esprit.canditature.client;

import esprit.canditature.dto.CandidateDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "CANDIDAT")
public interface CandidatClient {

    @GetMapping("/mic1/candidates/{id}")
    CandidateDto findById(@PathVariable("id") Long id);
}
