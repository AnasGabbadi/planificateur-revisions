package com.planificateur.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.planificateur.backend.model.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    boolean existsByEmail(String email);
}
