package esprit.canditature.dto;

import java.time.LocalDate;

public record ApplicationDetailsResponse(
        Long id,
        Long candidateId,
        Long jobId,
        String motivation,
        LocalDate applicationDate,
        CandidateDto candidate,
        JobDto job
) {
}
