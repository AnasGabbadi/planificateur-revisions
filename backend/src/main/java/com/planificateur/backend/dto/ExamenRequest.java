package com.planificateur.backend.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ExamenRequest(
        @NotBlank(message = "La matière est obligatoire.")
        String matiere,

        @NotNull(message = "La date est obligatoire.")
        @Future(message = "La date doit être dans le futur.")
        LocalDate date,

        @Min(value = 1, message = "La difficulté doit être comprise entre 1 et 3.")
        @Max(value = 3, message = "La difficulté doit être comprise entre 1 et 3.")
        Integer difficulte
) {
}