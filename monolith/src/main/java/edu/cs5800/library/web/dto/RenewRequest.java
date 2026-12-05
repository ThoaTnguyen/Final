package edu.cs5800.library.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record RenewRequest(
        @NotBlank @Schema(example = "loan-1", description = "loanId from the checkout response. The demo's first checkout is loan-1.") String loanId
) {
}
