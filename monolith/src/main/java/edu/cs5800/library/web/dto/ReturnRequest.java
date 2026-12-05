package edu.cs5800.library.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ReturnRequest(@NotBlank @Schema(example = "copy-gof-1") String copyId) {
}
