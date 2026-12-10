package com.santeplus.rendezvous_service.erreur;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(ErreurMetier.class)
    public ResponseEntity<ErreurApi> erreurMetier(ErreurMetier e) {
        return ResponseEntity.status(e.getStatut()).body(new ErreurApi(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class})
    public ResponseEntity<ErreurApi> requeteInvalide(Exception e) {
        ErreurApi erreur = new ErreurApi("REQUETE_INVALIDE", "Les données envoyées sont invalides.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erreur);
    }
}