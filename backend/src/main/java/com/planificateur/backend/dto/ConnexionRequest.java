package com.planificateur.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ConnexionRequest(
        @NotBlank(message = "L'adresse e-mail est obligatoire.") String email,
        @NotBlank(message = "Le mot de passe est obligatoire.") String motDePasse) {

    /** Évite d'écrire le mot de passe en clair dans les logs. */
    @Override
    public String toString() {
        return "ConnexionRequest[email=" + email + "]";
    }
}
