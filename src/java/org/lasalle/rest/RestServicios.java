package org.lasalle.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.SQLException;
import java.util.List;
import org.lasalle.controller.ControllerServicio;
import org.lasalle.controller.OperacionException;
import org.lasalle.model.Servicio;

@Path("servicios")
@Produces(MediaType.APPLICATION_JSON)
public class RestServicios {

    private final ControllerServicio controller = new ControllerServicio();

    @GET
    public Response listar() throws SQLException {
        List<Servicio> servicios = controller.listar();
        return RestUtils.ok(servicios);
    }

    @GET
    @Path("{id}")
    public Response obtener(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        Servicio servicio = controller.buscarPorId(id);
        if (servicio == null) {
            throw OperacionException.noEncontrado("No existe el servicio con id " + id + ".");
        }
        return RestUtils.ok(servicio);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response crear(String body) throws SQLException, OperacionException {
        Servicio recibido = RestUtils.parse(body, Servicio.class);
        Servicio servicio = validar(recibido, 0);
        return RestUtils.created(controller.insertar(servicio));
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response actualizar(@PathParam("id") String idTexto, String body)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (controller.buscarPorId(id) == null) {
            throw OperacionException.noEncontrado("No existe el servicio con id " + id + ".");
        }

        Servicio recibido = RestUtils.parse(body, Servicio.class);
        Servicio servicio = validar(recibido, id);
        if (!controller.actualizar(id, servicio)) {
            throw OperacionException.noEncontrado("No existe el servicio con id " + id + ".");
        }
        return RestUtils.ok(controller.buscarPorId(id));
    }

    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (!controller.eliminar(id)) {
            throw OperacionException.noEncontrado("No existe el servicio con id " + id + ".");
        }
        return RestUtils.ok(java.util.Map.of("result", "Servicio eliminado."));
    }

    private Servicio validar(Servicio recibido, int id) throws OperacionException {
        return new Servicio(
                id,
                RestUtils.max(recibido.getNombre(), 100, "nombre"),
                RestUtils.text(recibido.getDescripcion()),
                RestUtils.requiredPositive(recibido.getPrecioBase(), "precioBase"),
                RestUtils.optionalPositive(recibido.getHorasEstimadas(), "horasEstimadas"));
    }
}
