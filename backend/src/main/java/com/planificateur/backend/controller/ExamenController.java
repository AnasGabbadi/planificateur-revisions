package com.planificateur.backend.controller;

import java.util.List;

import com.planificateur.backend.dto.ExamenRequest;
import com.planificateur.backend.dto.ExamenResponse;
import com.planificateur.backend.service.ExamenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/examens")
public class ExamenController {

    private final ExamenService examenService;

    public ExamenController(ExamenService examenService) {
        this.examenService = examenService;
    }

    @PostMapping
    public ResponseEntity<ExamenResponse> ajouter(@Valid @RequestBody ExamenRequest demande) {
        ExamenResponse examen = examenService.ajouter(demande);
        return ResponseEntity.status(201).body(examen);
    }

    @GetMapping
    public ResponseEntity<List<ExamenResponse>> lister() {
        List<ExamenResponse> examens = examenService.listerPourUtilisateurConnecte();
        return ResponseEntity.ok(examens);
    }
}