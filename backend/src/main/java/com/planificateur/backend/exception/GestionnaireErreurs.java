package com.planificateur.backend.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import com.planificateur.backend.exception.ExamenNonTrouveException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.planificateur.backend.dto.ErreurResponse;

@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler(EmailDejaUtiliseException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErreurResponse emailDejaUtilise(EmailDejaUtiliseException exception) {
        return new ErreurResponse(exception.getMessage(), Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErreurResponse identifiantsIncorrects(AuthenticationException exception) {
        return new ErreurResponse("E-mail ou mot de passe incorrect.", Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErreurResponse donneesInvalides(MethodArgumentNotValidException exception) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(erreur -> erreurs.putIfAbsent(erreur.getField(), erreur.getDefaultMessage()));
        return new ErreurResponse("Les données saisies sont invalides.", erreurs);
    }
    @ExceptionHandler(ExamenNonTrouveException.class)
@ResponseStatus(HttpStatus.NOT_FOUND)
public ErreurResponse examenNonTrouve(ExamenNonTrouveException exception) {
    return new ErreurResponse(exception.getMessage(), Map.of());
}
}
