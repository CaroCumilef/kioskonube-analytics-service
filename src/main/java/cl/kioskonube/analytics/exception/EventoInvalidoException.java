package cl.kioskonube.analytics.exception;

/** Payload que nunca se podrá procesar (JSON roto o campos obligatorios ausentes): va directo a la DLT. */
public class EventoInvalidoException extends RuntimeException {

    public EventoInvalidoException(String message, Throwable cause) {
        super(message, cause);
    }
}
