package se.connectly.opportunity.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApplicationForm(
        @NotBlank @Size(max = 2000)
        String message
) {
}