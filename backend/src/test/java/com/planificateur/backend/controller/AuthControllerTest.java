package com.planificateur.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.planificateur.backend.dto.UtilisateurResponse;
import com.planificateur.backend.exception.EmailDejaUtiliseException;
import com.planificateur.backend.exception.GestionnaireErreurs;
import com.planificateur.backend.service.UtilisateurService;

class AuthControllerTest {

    private final UtilisateurService utilisateurService = mock(UtilisateurService.class);

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(utilisateurService))
            .setControllerAdvice(new GestionnaireErreurs())
            .build();

    @Test
    void renvoie201QuandLeCompteEstCree() throws Exception {
        when(utilisateurService.inscrire(any())).thenReturn(new UtilisateurResponse(1L, "etudiant@example.com"));

        inscrire("etudiant@example.com", "motdepasse123")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("etudiant@example.com"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }

    @Test
    void renvoie409QuandLEmailEstDejaUtilise() throws Exception {
        when(utilisateurService.inscrire(any())).thenThrow(new EmailDejaUtiliseException());

        inscrire("etudiant@example.com", "motdepasse123")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Cette adresse e-mail est déjà utilisée."));
    }

    @Test
    void renvoie400QuandLesDonneesSontInvalides() throws Exception {
        inscrire("pas-un-email", "1234567")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.email").exists())
                .andExpect(jsonPath("$.erreurs.motDePasse").exists());

        verifyNoInteractions(utilisateurService);
    }

    @Test
    void renvoie400QuandLeMotDePasseDepasse72Octets() throws Exception {
        inscrire("etudiant@example.com", "é".repeat(37)).andExpect(status().isBadRequest());

        verifyNoInteractions(utilisateurService);
    }

    private ResultActions inscrire(String email, String motDePasse) throws Exception {
        return mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"motDePasse\":\"%s\"}".formatted(email, motDePasse)));
    }
}
