package edu.cs5800.library.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(
        @Positive @Schema(example = "400", description = "Cents. 400 is the guest fine from the demo after a 3-day late return.") int amountCents
) {
}
