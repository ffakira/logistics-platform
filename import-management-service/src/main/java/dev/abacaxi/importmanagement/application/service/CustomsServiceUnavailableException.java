package dev.abacaxi.importmanagement.application.service;

public class CustomsServiceUnavailableException extends RuntimeException {

    public CustomsServiceUnavailableException(Throwable cause) {
        super("Customs service is currently unavailable", cause);
    }
}
