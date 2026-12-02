package esprit.canditature.dto;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record ApplicationUpdateRequest(
        @Pattern(regexp = ".*\\S.*", message = "must not be blank") String motivation,
        @PastOrPresent LocalDate applicationDate
) {
}
