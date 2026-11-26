package org.lasalle.rest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Fábrica única de Gson. Las fechas se serializan y deserializan con el
 * formato yyyy-MM-dd'T'HH:mm:ss, sin zona horaria.
 */
public final class GsonFactory {

    public static final DateTimeFormatter DATE_FORMATTER
            = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .serializeNulls()
            .disableHtmlEscaping()
            .create();

    private GsonFactory() {
    }

    public static Gson get() {
        return GSON;
    }

    private static final class LocalDateTimeAdapter
            implements JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {

        @Override
        public JsonElement serialize(LocalDateTime value, Type type,
                JsonSerializationContext context) {
            if (value == null) {
                return JsonNull.INSTANCE;
            }
            return new JsonPrimitive(DATE_FORMATTER.format(value));
        }

        @Override
        public LocalDateTime deserialize(JsonElement element, Type type,
                JsonDeserializationContext context) throws JsonParseException {
            if (element == null || element.isJsonNull()) {
                return null;
            }
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                throw new JsonParseException(
                        "Fecha inválida. Usa el formato yyyy-MM-dd'T'HH:mm:ss.");
            }
            String texto = element.getAsString();
            if (texto == null || texto.isBlank()) {
                return null;
            }
            try {
                return LocalDateTime.parse(texto, DATE_FORMATTER);
            } catch (DateTimeParseException ex) {
                throw new JsonParseException(
                        "Fecha inválida. Usa el formato yyyy-MM-dd'T'HH:mm:ss.", ex);
            }
        }
    }
}
