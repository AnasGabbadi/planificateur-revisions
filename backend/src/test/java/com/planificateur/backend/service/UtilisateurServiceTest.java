package com.planificateur.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.planificateur.backend.dto.InscriptionRequest;
import com.planificateur.backend.dto.UtilisateurResponse;
import com.planificateur.backend.exception.EmailDejaUtiliseException;
import com.planificateur.backend.model.Utilisateur;
import com.planificateur.backend.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    private static final String MOT_DE_PASSE = "motdepasse123";

    @Mock
    private UtilisateurRepository utilisateurRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private UtilisateurService utilisateurService;

    @BeforeEach
    void preparer() {
        utilisateurService = new UtilisateurService(utilisateurRepository, passwordEncoder);
    }

    @Test
    void inscrireEnregistreUnMotDePasseHacheEnBCrypt() {
        when(utilisateurRepository.saveAndFlush(any())).thenAnswer(appel -> appel.getArgument(0));

        UtilisateurResponse reponse = utilisateurService.inscrire(
                new InscriptionRequest("etudiant@example.com", MOT_DE_PASSE));

        ArgumentCaptor<Utilisateur> enregistre = ArgumentCaptor.forClass(Utilisateur.class);
        verify(utilisateurRepository).saveAndFlush(enregistre.capture());
        assertThat(enregistre.getValue().getMotDePasse()).startsWith("$2").isNotEqualTo(MOT_DE_PASSE);
        assertThat(passwordEncoder.matches(MOT_DE_PASSE, enregistre.getValue().getMotDePasse())).isTrue();
        assertThat(reponse.email()).isEqualTo("etudiant@example.com");
    }

    @Test
    void inscrireRefuseUnEmailDejaUtiliseSansTenirCompteDeLaCasse() {
        when(utilisateurRepository.existsByEmail("etudiant@example.com")).thenReturn(true);

        assertThatThrownBy(() -> utilisateurService.inscrire(
                new InscriptionRequest("Etudiant@Example.com", MOT_DE_PASSE)))
                .isInstanceOf(EmailDejaUtiliseException.class)
                .hasMessage("Cette adresse e-mail est déjà utilisée.");

        verify(utilisateurRepository, never()).saveAndFlush(any());
    }

    @Test
    void inscrireRefuseUnEmailEnregistreEntreTempsParUneAutreRequete() {
        when(utilisateurRepository.saveAndFlush(any()))
                .thenThrow(new DataIntegrityViolationException("contrainte d'unicité"));

        assertThatThrownBy(() -> utilisateurService.inscrire(
                new InscriptionRequest("etudiant@example.com", MOT_DE_PASSE)))
                .isInstanceOf(EmailDejaUtiliseException.class);
    }
}
