package se.connectly.opportunity;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record OpportunityForm(
        @NotBlank @Size(max = 150)
        String title,

        @NotBlank @Size(max = 5000)
        String description,

        @Size(max =100)
        String location,

        @Size(max = 200)
        String compensation,

        @FutureOrPresent
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate deadline
) {
}
