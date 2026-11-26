package org.lasalle.rest;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Garantiza que los 404/405/415 generados por Jersey también salgan como JSON.
 */
@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {

    @Override
    public Response toResponse(WebApplicationException exception) {
        int status = exception.getResponse() == null
                ? 500
                : exception.getResponse().getStatus();

        String mensaje;
        switch (status) {
            case 404:
                mensaje = "Recurso no encontrado.";
                break;
            case 405:
                mensaje = "Método no permitido.";
                break;
            case 415:
                mensaje = "Tipo de contenido no soportado.";
                break;
            default:
                mensaje = "No fue posible procesar la solicitud.";
                break;
        }
        return RestUtils.error(status, mensaje);
    }
}
