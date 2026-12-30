package com.planificateur.backend.dto;

import java.util.Map;

/** Corps des réponses d'erreur : un message général et, si besoin, le détail par champ. */
public record ErreurResponse(String message, Map<String, String> erreurs) {
}
