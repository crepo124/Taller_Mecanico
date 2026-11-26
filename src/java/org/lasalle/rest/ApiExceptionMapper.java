package org.lasalle.rest;

import com.google.gson.JsonParseException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import org.lasalle.controller.OperacionException;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        OperacionException operacion = buscar(exception, OperacionException.class);
        if (operacion != null) {
            switch (operacion.getTipo()) {
                case VALIDACION:
                    return RestUtils.error(400, operacion.getMessage());
                case NO_ENCONTRADO:
                    return RestUtils.error(404, operacion.getMessage());
                case CONFLICTO:
                    return RestUtils.error(409, operacion.getMessage());
                default:
                    return RestUtils.error(500, "Error interno del servidor.");
            }
        }

        if (buscar(exception, JsonParseException.class) != null) {
            return RestUtils.error(400,
                    "JSON inválido. Revisa el formato de los campos y las fechas.");
        }

        SQLException sqlException = buscar(exception, SQLException.class);
        if (sqlException != null) {
            if (esConflicto(sqlException)) {
                return RestUtils.error(409,
                        "No se puede completar la operación porque el registro "
                        + "está relacionado con otros datos.");
            }
            exception.printStackTrace();
            return RestUtils.error(500, "Error interno del servidor.");
        }

        WebApplicationException webException = buscar(exception, WebApplicationException.class);
        if (webException != null && webException.getResponse() != null) {
            int status = webException.getResponse().getStatus();
            if (status == 404) {
                return RestUtils.error(404, "Recurso no encontrado.");
            }
            if (status == 405) {
                return RestUtils.error(405, "Método no permitido.");
            }
            if (status == 415) {
                return RestUtils.error(415, "Tipo de contenido no soportado.");
            }
            return RestUtils.error(status, "No fue posible procesar la solicitud.");
        }

        exception.printStackTrace();
        return RestUtils.error(500, "Error interno del servidor.");
    }

    private boolean esConflicto(SQLException exception) {
        if (exception instanceof SQLIntegrityConstraintViolationException) {
            return true;
        }
        String estado = exception.getSQLState();
        return estado != null && estado.startsWith("23");
    }

    private <T extends Throwable> T buscar(Throwable exception, Class<T> tipo) {
        Throwable actual = exception;
        while (actual != null) {
            if (tipo.isInstance(actual)) {
                return tipo.cast(actual);
            }
            actual = actual.getCause();
        }
        return null;
    }
}
