package com.planificateur.backend.dto;

import java.time.LocalDate;

import com.planificateur.backend.model.Examen;

public class ExamenResponse {

    private Long id;
    private String matiere;
    private LocalDate date;
    private Integer difficulte;

    public ExamenResponse() {
    }

    public ExamenResponse(Long id, String matiere, LocalDate date, Integer difficulte) {
        this.id = id;
        this.matiere = matiere;
        this.date = date;
        this.difficulte = difficulte;
    }

    public Long getId() {
        return id;
    }

    public String getMatiere() {
        return matiere;
    }

    public void setMatiere(String matiere) {
        this.matiere = matiere;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Integer getDifficulte() {
        return difficulte;
    }

    public void setDifficulte(Integer difficulte) {
        this.difficulte = difficulte;
    }

    public Long id() {
        return id;
    }

    public String matiere() {
        return matiere;
    }

    public LocalDate date() {
        return date;
    }

    public Integer difficulte() {
        return difficulte;
    }

    public static ExamenResponse depuis(Examen examen) {
        return new ExamenResponse(
                examen.getId(),
                examen.getMatiere(),
                examen.getDate(),
                examen.getDifficulte()
        );
    }
}