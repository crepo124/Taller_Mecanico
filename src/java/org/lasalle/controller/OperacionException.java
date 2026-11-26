package org.lasalle.controller;

/**
 * Excepción de negocio usada por los controllers y recursos REST para
 * distinguir validaciones, recursos inexistentes y conflictos de integridad.
 */
public class OperacionException extends Exception {

    private static final long serialVersionUID = 1L;

    public enum Tipo {
        VALIDACION,
        NO_ENCONTRADO,
        CONFLICTO
    }

    private final Tipo tipo;

    public OperacionException(Tipo tipo, String mensaje) {
        super(mensaje);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public static OperacionException validacion(String mensaje) {
        return new OperacionException(Tipo.VALIDACION, mensaje);
    }

    public static OperacionException noEncontrado(String mensaje) {
        return new OperacionException(Tipo.NO_ENCONTRADO, mensaje);
    }

    public static OperacionException conflicto(String mensaje) {
        return new OperacionException(Tipo.CONFLICTO, mensaje);
    }
}
