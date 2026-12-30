package com.planificateur.backend.dto;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InscriptionRequest(
        @NotBlank(message = "L'adresse e-mail est obligatoire.")
        @Email(message = "L'adresse e-mail n'est pas valide.")
        @Size(max = 255, message = "L'adresse e-mail est trop longue.")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire.")
        @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.")
        String motDePasse) {

    private static final int BCRYPT_OCTETS_MAX = 72;

    /** BCrypt refuse les mots de passe de plus de 72 octets (un caractère accentué en compte 2). */
    @AssertTrue(message = "Le mot de passe est trop long (72 octets maximum).")
    public boolean isLongueurMotDePasseAcceptee() {
        return motDePasse == null
                || motDePasse.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_OCTETS_MAX;
    }

    /** Évite d'écrire le mot de passe en clair dans les logs. */
    @Override
    public String toString() {
        return "InscriptionRequest[email=" + email + "]";
    }
}
