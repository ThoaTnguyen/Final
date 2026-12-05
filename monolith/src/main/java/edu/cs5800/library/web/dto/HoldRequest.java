package edu.cs5800.library.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record HoldRequest(
        @NotBlank @Schema(example = "patron-grace") String patronId,
        @NotBlank @Schema(example = "book-gof", description = "Title id. copy-gof-1 belongs to book-gof.") String bookId
) {
}
