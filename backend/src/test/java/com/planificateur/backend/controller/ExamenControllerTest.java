
package com.planificateur.backend.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.util.Optional;

import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpSession;

import com.planificateur.backend.config.SecurityConfig;
import com.planificateur.backend.dto.ExamenRequest;
import com.planificateur.backend.exception.GestionnaireErreurs;
import com.planificateur.backend.model.Examen;
import com.planificateur.backend.model.Utilisateur;
import com.planificateur.backend.repository.ExamenRepository;
import com.planificateur.backend.repository.UtilisateurRepository;
import com.planificateur.backend.service.ExamenService;
import com.planificateur.backend.service.UtilisateurDetailsService;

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
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@SpringJUnitWebConfig(ExamenControllerTest.Config.class)
class ExamenControllerTest {

    @Configuration
    @EnableWebMvc
    @Import({
        SecurityConfig.class,
        ConnexionController.class,
        ExamenController.class,
        ExamenService.class,
        UtilisateurDetailsService.class,
        GestionnaireErreurs.class
})
    static class Config {

        @Bean
        ExamenRepository examenRepository() {
            return mock(ExamenRepository.class);
        }

        @Bean
        UtilisateurRepository utilisateurRepository() {
            return mock(UtilisateurRepository.class);
        }
    }

    @Autowired
    WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    Filter securite;

    @Autowired
    ExamenRepository examenRepository;

    @Autowired
    UtilisateurRepository utilisateurRepository;

    @Autowired
    PasswordEncoder encoder;

    private MockMvc mockMvc;
    private Utilisateur utilisateur;

    @BeforeEach
    void preparer() {

        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(securite)
                .build();

        reset(examenRepository, utilisateurRepository);

        utilisateur = mock(Utilisateur.class);

        when(utilisateur.getId()).thenReturn(1L);
        when(utilisateur.getEmail()).thenReturn("etudiant@example.com");
        when(utilisateur.getMotDePasse()).thenReturn(encoder.encode("motdepasse123"));

        when(utilisateurRepository.findByEmail("etudiant@example.com"))
                .thenReturn(Optional.of(utilisateur));
    }

    @Test
    void modifierUnExamenAvecSucces() throws Exception {

        Examen examen = new Examen(
                "Physique",
                LocalDate.now().plusDays(20),
                1,
                utilisateur
        );

        examen.setId(10L);

        when(examenRepository.findByIdAndUtilisateurId(10L, 1L))
                .thenReturn(Optional.of(examen));

        when(examenRepository.saveAndFlush(examen))
                .thenReturn(examen);

        MockHttpSession session = connecter();

        String date = LocalDate.now().plusDays(30).toString();

        mockMvc.perform(put("/api/examens/10")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "matiere": "Mathematiques",
                                    "date": "%s",
                                    "difficulte": 2
                                }
                                """.formatted(date)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.matiere").value("Mathematiques"))
                .andExpect(jsonPath("$.difficulte").value(2));

        verify(examenRepository).saveAndFlush(examen);
    }

    @Test
    void supprimerUnExamenAvecSucces() throws Exception {

        Examen examen = new Examen(
                "Physique",
                LocalDate.now().plusDays(20),
                1,
                utilisateur
        );

        examen.setId(10L);

        when(examenRepository.findByIdAndUtilisateurId(10L, 1L))
                .thenReturn(Optional.of(examen));

        MockHttpSession session = connecter();

        mockMvc.perform(delete("/api/examens/10")
                        .session(session))
                .andExpect(status().isNoContent());

        verify(examenRepository).delete(examen);
    }

    @Test
    void refuseDeModifierUnExamenInexistantOuNonAutorise() throws Exception {

        when(examenRepository.findByIdAndUtilisateurId(20L, 1L))
                .thenReturn(Optional.empty());

        MockHttpSession session = connecter();

        String date = LocalDate.now().plusDays(30).toString();

        mockMvc.perform(put("/api/examens/20")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "matiere": "Mathematiques",
                                    "date": "%s",
                                    "difficulte": 2
                                }
                                """.formatted(date)))
                .andExpect(status().isNotFound());

        verify(examenRepository, never()).saveAndFlush(any());
    }

    @Test
    void refuseDeSupprimerUnExamenInexistantOuNonAutorise() throws Exception {

        when(examenRepository.findByIdAndUtilisateurId(20L, 1L))
                .thenReturn(Optional.empty());

        MockHttpSession session = connecter();

        mockMvc.perform(delete("/api/examens/20")
                        .session(session))
                .andExpect(status().isNotFound());

        verify(examenRepository, never()).delete(any(Examen.class));
    }

    private MockHttpSession connecter() throws Exception {

        return (MockHttpSession) mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "etudiant@example.com",
                                    "motDePasse": "motdepasse123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn()
                .getRequest()
                .getSession(false);
    }
}
