package com.planificateur.backend.dto;

import com.planificateur.backend.model.Utilisateur;

public record UtilisateurResponse(Long id, String email) {

    public static UtilisateurResponse depuis(Utilisateur utilisateur) {
        return new UtilisateurResponse(utilisateur.getId(), utilisateur.getEmail());
    }
}
