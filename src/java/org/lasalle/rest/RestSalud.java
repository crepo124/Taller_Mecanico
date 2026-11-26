package org.lasalle.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import org.lasalle.controller.ConnectionMysql;

@Path("salud")
@Produces(MediaType.APPLICATION_JSON)
public class RestSalud {

    @GET
    public Response comprobar() {
        try (Connection conn = new ConnectionMysql().open()) {
            if (conn == null) {
                return RestUtils.error(500, "No fue posible conectar con la base de datos.");
            }
            return RestUtils.ok(Map.of("status", "ok"));
        } catch (SQLException ex) {
            ex.printStackTrace();
            return RestUtils.error(500, "No fue posible conectar con la base de datos.");
        }
    }
}
