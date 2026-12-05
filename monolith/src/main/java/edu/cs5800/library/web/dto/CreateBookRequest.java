package edu.cs5800.library.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "A new title. ISBN must be new. 0201633612, 0441172717, and 0132350882 are already in the demo catalog.")
public record CreateBookRequest(
        @NotBlank @Schema(example = "9780134757599") String isbn,
        @NotBlank @Schema(example = "Refactoring") String title,
        @NotBlank @Schema(example = "Martin Fowler") String author
) {
}
