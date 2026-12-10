package com.santeplus.notifications_service.erreur;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ErreurMetier extends RuntimeException {

    private final HttpStatus statut;
    private final String code;

    public ErreurMetier(HttpStatus statut, String code, String message) {
        super(message);
        this.statut = statut;
        this.code = code;
    }
}