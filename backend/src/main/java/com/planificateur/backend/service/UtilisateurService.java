package com.planificateur.backend.service;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.planificateur.backend.dto.InscriptionRequest;
import com.planificateur.backend.dto.UtilisateurResponse;
import com.planificateur.backend.exception.EmailDejaUtiliseException;
import com.planificateur.backend.model.Utilisateur;
import com.planificateur.backend.repository.UtilisateurRepository;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UtilisateurResponse inscrire(InscriptionRequest demande) {
        // Anas@Mail.com et anas@mail.com désignent le même compte
        String email = demande.email().trim().toLowerCase(Locale.ROOT);

        if (utilisateurRepository.existsByEmail(email)) {
            throw new EmailDejaUtiliseException();
        }

        Utilisateur utilisateur = new Utilisateur(email, passwordEncoder.encode(demande.motDePasse()));
        try {
            return UtilisateurResponse.depuis(utilisateurRepository.saveAndFlush(utilisateur));
        } catch (DataIntegrityViolationException exception) {
            // Deux inscriptions simultanées : la contrainte d'unicité en base tranche
            throw new EmailDejaUtiliseException();
        }
    }
}
