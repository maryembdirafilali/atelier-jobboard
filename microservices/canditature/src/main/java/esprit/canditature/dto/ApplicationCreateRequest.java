package esprit.canditature.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record ApplicationCreateRequest(
        @NotNull Long candidateId,
        @NotNull Long jobId,
        @NotBlank String motivation,
        @PastOrPresent LocalDate applicationDate
) {
}
