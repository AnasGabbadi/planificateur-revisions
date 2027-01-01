package com.planificateur.backend.service;

import com.planificateur.backend.dto.ExamenRequest;
import com.planificateur.backend.dto.ExamenResponse;
import com.planificateur.backend.exception.ExamenNonTrouveException;
import com.planificateur.backend.exception.UtilisateurNonTrouveException;
import com.planificateur.backend.model.Examen;
import com.planificateur.backend.model.Utilisateur;
import com.planificateur.backend.repository.ExamenRepository;
import com.planificateur.backend.repository.UtilisateurRepository;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExamenService {

    private final ExamenRepository examenRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final Validator validator;

    public ExamenService(ExamenRepository examenRepository,
                         UtilisateurRepository utilisateurRepository,
                         Validator validator) {
        this.examenRepository = examenRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.validator = validator;
    }

    @Transactional
    public ExamenResponse ajouter(ExamenRequest demande) {

        var violations = validator.validate(demande);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException(
                    violations.iterator().next().getMessage());
        }

        Utilisateur utilisateur = recupererUtilisateurConnecte();
        Examen examen = new Examen();
        examen.setMatiere(demande.matiere());
        examen.setDate(demande.date());
        examen.setDifficulte(demande.difficulte());
        examen.setUtilisateur(utilisateur);

        examen = examenRepository.saveAndFlush(examen);
        return ExamenResponse.depuis(examen);
    }

    @Transactional
    public ExamenResponse modifier(Long examenId, ExamenRequest demande) {

        var violations = validator.validate(demande);
        if (!violations.isEmpty()) {
            throw new IllegalArgumentException(
                    violations.iterator().next().getMessage());
        }

        Utilisateur utilisateur = recupererUtilisateurConnecte();

        Examen examen = examenRepository
                .findByIdAndUtilisateurId(examenId, utilisateur.getId())
                .orElseThrow(() -> new ExamenNonTrouveException(
                        "Examen introuvable ou accès non autorisé."));

        examen.setMatiere(demande.matiere());
        examen.setDate(demande.date());
        examen.setDifficulte(demande.difficulte());

        examen = examenRepository.saveAndFlush(examen);

        return ExamenResponse.depuis(examen);
    }

    @Transactional
    public void supprimer(Long examenId) {

        Utilisateur utilisateur = recupererUtilisateurConnecte();

        Examen examen = examenRepository
                .findByIdAndUtilisateurId(examenId, utilisateur.getId())
                .orElseThrow(() -> new ExamenNonTrouveException(
                        "Examen introuvable ou accès non autorisé."));

        examenRepository.delete(examen);
    }

    public List<ExamenResponse> listerPourUtilisateurConnecte() {
        Utilisateur utilisateur = recupererUtilisateurConnecte();
        List<Examen> examens = examenRepository.findByUtilisateurOrderByDateAsc(utilisateur);
        return examens.stream()
                .map(ExamenResponse::depuis)
                .collect(Collectors.toList());
    }

    private Utilisateur recupererUtilisateurConnecte() {
        var auth = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new UtilisateurNonTrouveException("Aucun utilisateur authentifié");
        }

        String email = auth.getName();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new UtilisateurNonTrouveException(
                        "Utilisateur introuvable : " + email));
    }
}