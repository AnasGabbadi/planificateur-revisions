package com.planificateur.backend.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import jakarta.servlet.Filter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import com.planificateur.backend.config.SecurityConfig;
import com.planificateur.backend.exception.GestionnaireErreurs;
import com.planificateur.backend.model.Utilisateur;
import com.planificateur.backend.repository.UtilisateurRepository;
import com.planificateur.backend.service.UtilisateurDetailsService;

/** Critères d'acceptation de US2, sans base de données. */
@SpringJUnitWebConfig(ConnexionTest.Config.class)
class ConnexionTest {

    @Configuration
    @EnableWebMvc
    @Import({ SecurityConfig.class, ConnexionController.class, GestionnaireErreurs.class,
            UtilisateurDetailsService.class })
    static class Config {
        @Bean
        UtilisateurRepository utilisateurRepository() {
            return mock(UtilisateurRepository.class);
        }
    }

    @Autowired WebApplicationContext context;
    @Autowired @Qualifier("springSecurityFilterChain") Filter securite;
    @Autowired UtilisateurRepository repository;
    @Autowired PasswordEncoder encoder;

    private MockMvc mockMvc;

    @BeforeEach
    void preparer() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securite).build();
        when(repository.findByEmail("etudiant@example.com"))
                .thenReturn(Optional.of(new Utilisateur("etudiant@example.com", encoder.encode("motdepasse123"))));
    }

    @Test
    void refuseDeFauxIdentifiants() throws Exception {
        connecter("mauvais-mot-de-passe").andExpect(status().isUnauthorized());
    }

    @Test
    void lesPagesPriveesSontFermeesApresDeconnexion() throws Exception {
        MockHttpSession session = (MockHttpSession) connecter("motdepasse123")
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        mockMvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/logout").session(session)).andExpect(status().isNoContent());

        assertTrue(session.isInvalid());
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
    }

    private ResultActions connecter(String motDePasse) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"etudiant@example.com\",\"motDePasse\":\"%s\"}".formatted(motDePasse)));
    }
}
