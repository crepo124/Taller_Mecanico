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
import org.lasalle.controller.ControllerProveedor;
import org.lasalle.controller.OperacionException;
import org.lasalle.model.Proveedor;

@Path("proveedores")
@Produces(MediaType.APPLICATION_JSON)
public class RestProveedores {

    private final ControllerProveedor controller = new ControllerProveedor();

    @GET
    public Response listar() throws SQLException {
        List<Proveedor> proveedores = controller.listar();
        return RestUtils.ok(proveedores);
    }

    @GET
    @Path("{id}")
    public Response obtener(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        Proveedor proveedor = controller.buscarPorId(id);
        if (proveedor == null) {
            throw OperacionException.noEncontrado(
                    "No existe el proveedor con id " + id + ".");
        }
        return RestUtils.ok(proveedor);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response crear(String body) throws SQLException, OperacionException {
        Proveedor recibido = RestUtils.parse(body, Proveedor.class);
        Proveedor proveedor = new Proveedor(
                0,
                RestUtils.max(recibido.getNombre(), 100, "nombre"),
                RestUtils.optional(recibido.getRepresentante(), 100, "representante"),
                RestUtils.max(recibido.getTelefono(), 20, "telefono"),
                RestUtils.optional(recibido.getCorreo(), 100, "correo"),
                RestUtils.text(recibido.getDireccion()));
        return RestUtils.created(controller.insertar(proveedor));
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response actualizar(@PathParam("id") String idTexto, String body)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (controller.buscarPorId(id) == null) {
            throw OperacionException.noEncontrado(
                    "No existe el proveedor con id " + id + ".");
        }

        Proveedor recibido = RestUtils.parse(body, Proveedor.class);
        Proveedor proveedor = new Proveedor(
                id,
                RestUtils.max(recibido.getNombre(), 100, "nombre"),
                RestUtils.optional(recibido.getRepresentante(), 100, "representante"),
                RestUtils.max(recibido.getTelefono(), 20, "telefono"),
                RestUtils.optional(recibido.getCorreo(), 100, "correo"),
                RestUtils.text(recibido.getDireccion()));

        if (!controller.actualizar(id, proveedor)) {
            throw OperacionException.noEncontrado(
                    "No existe el proveedor con id " + id + ".");
        }
        return RestUtils.ok(controller.buscarPorId(id));
    }

    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (!controller.eliminar(id)) {
            throw OperacionException.noEncontrado(
                    "No existe el proveedor con id " + id + ".");
        }
        return RestUtils.ok(java.util.Map.of("result", "Proveedor eliminado."));
    }
}
