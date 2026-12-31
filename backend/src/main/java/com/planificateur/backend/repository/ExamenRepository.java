package com.planificateur.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.planificateur.backend.model.Examen;
import com.planificateur.backend.model.Utilisateur;

public interface ExamenRepository extends JpaRepository<Examen, Long> {

    List<Examen> findByUtilisateurOrderByDateAsc(Utilisateur utilisateur);

    Optional<Examen> findByIdAndUtilisateurId(Long examenId, Long utilisateurId);
}