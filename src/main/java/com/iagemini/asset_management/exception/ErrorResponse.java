package com.iagemini.asset_management.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@AllArgsConstructor
public class ErrorResponse {

    //il momento in cui si è verificato l'errore (in UTC);
    private OffsetDateTime timestamp;

    //il codice di stato HTTP numerico e la sua descrizione;
    private int status;

    private String error;

    //un messaggio chiaro e comprensibile per il client;
    private String message;

    //il percorso (URI) dell'endpoint chiamato.
    private String path;
}
