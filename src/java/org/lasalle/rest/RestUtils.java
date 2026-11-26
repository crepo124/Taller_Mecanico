package org.lasalle.rest;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.lasalle.controller.OperacionException;

public final class RestUtils {

    private static final Gson GSON = GsonFactory.get();

    private RestUtils() {
    }

    public static Response ok(Object body) {
        return json(200, body);
    }

    public static Response created(Object body) {
        return json(201, body);
    }

    public static Response error(int status, String mensaje) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("result", mensaje);
        return json(status, body);
    }

    public static Response json(int status, Object body) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE.withCharset(StandardCharsets.UTF_8.name()))
                .entity(GSON.toJson(body))
                .build();
    }

    public static <T> T parse(String body, Class<T> tipo) throws OperacionException {
        if (body == null || body.isBlank()) {
            throw OperacionException.validacion("El cuerpo JSON es obligatorio.");
        }
        try {
            T resultado = GSON.fromJson(body, tipo);
            if (resultado == null) {
                throw OperacionException.validacion("El cuerpo JSON no puede ser nulo.");
            }
            return resultado;
        } catch (JsonParseException | IllegalStateException ex) {
            throw OperacionException.validacion("JSON inválido: " + ex.getMessage());
        }
    }

    public static int parseId(String valor, String nombre) throws OperacionException {
        if (valor == null || valor.isBlank()) {
            throw OperacionException.validacion("El " + nombre + " es obligatorio.");
        }
        try {
            int id = Integer.parseInt(valor.trim());
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException ex) {
            throw OperacionException.validacion(
                    "El " + nombre + " debe ser un número entero mayor que 0.");
        }
    }

    public static String required(String valor, String campo) throws OperacionException {
        if (valor == null || valor.isBlank()) {
            throw OperacionException.validacion("El campo '" + campo + "' es obligatorio.");
        }
        return valor.trim();
    }

    public static String max(String valor, int maximo, String campo) throws OperacionException {
        String limpio = required(valor, campo);
        if (limpio.length() > maximo) {
            throw OperacionException.validacion(
                    "El campo '" + campo + "' no puede exceder " + maximo + " caracteres.");
        }
        return limpio;
    }

    public static String optional(String valor, int maximo, String campo)
            throws OperacionException {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String limpio = valor.trim();
        if (limpio.length() > maximo) {
            throw OperacionException.validacion(
                    "El campo '" + campo + "' no puede exceder " + maximo + " caracteres.");
        }
        return limpio;
    }

    public static String text(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    public static BigDecimal requiredPositive(BigDecimal valor, String campo)
            throws OperacionException {
        if (valor == null) {
            throw OperacionException.validacion("El campo '" + campo + "' es obligatorio.");
        }
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw OperacionException.validacion(
                    "El campo '" + campo + "' debe ser mayor que 0.");
        }
        return valor;
    }

    public static BigDecimal optionalPositive(BigDecimal valor, String campo)
            throws OperacionException {
        if (valor == null) {
            return null;
        }
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw OperacionException.validacion(
                    "El campo '" + campo + "' debe ser mayor que 0.");
        }
        return valor;
    }

    public static BigDecimal optionalNonNegative(BigDecimal valor, String campo)
            throws OperacionException {
        if (valor == null) {
            return null;
        }
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw OperacionException.validacion(
                    "El campo '" + campo + "' no puede ser negativo.");
        }
        return valor;
    }

    public static int requiredPositive(Integer valor, String campo) throws OperacionException {
        if (valor == null) {
            throw OperacionException.validacion("El campo '" + campo + "' es obligatorio.");
        }
        if (valor <= 0) {
            throw OperacionException.validacion(
                    "El campo '" + campo + "' debe ser mayor que 0.");
        }
        return valor;
    }

    public static int requiredNonNegative(Integer valor, String campo)
            throws OperacionException {
        if (valor == null) {
            throw OperacionException.validacion("El campo '" + campo + "' es obligatorio.");
        }
        if (valor < 0) {
            throw OperacionException.validacion(
                    "El campo '" + campo + "' no puede ser negativo.");
        }
        return valor;
    }

    public static Integer optionalNonNegative(Integer valor, String campo)
            throws OperacionException {
        if (valor == null) {
            return null;
        }
        if (valor < 0) {
            throw OperacionException.validacion(
                    "El campo '" + campo + "' no puede ser negativo.");
        }
        return valor;
    }
}
