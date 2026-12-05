package edu.cs5800.library.web.dto;

import edu.cs5800.library.domain.MembershipType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "A new patron. Email must be new. The seeded accounts ada@shelfwise.test, grace@shelfwise.test, and alan@shelfwise.test are already taken.")
public record CreatePatronRequest(
        @NotBlank @Schema(example = "Ada Lovelace") String name,
        @NotBlank @Email @Schema(example = "ada.extra@shelfwise.test") String email,
        @NotNull @Schema(example = "FACULTY") MembershipType membership
) {
}
