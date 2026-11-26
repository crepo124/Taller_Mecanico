package org.lasalle.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.SQLException;
import java.util.List;
import org.lasalle.controller.ControllerCliente;
import org.lasalle.controller.OperacionException;
import org.lasalle.model.Cliente;

@Path("clientes")
@Produces(MediaType.APPLICATION_JSON)
public class RestClientes {

    private final ControllerCliente controller = new ControllerCliente();

    @GET
    public Response listar(@QueryParam("buscar") String buscar) throws SQLException {
        List<Cliente> clientes = controller.listar(buscar);
        return RestUtils.ok(clientes);
    }

    @GET
    @Path("{id}")
    public Response obtener(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        Cliente cliente = controller.buscarPorId(id);
        if (cliente == null) {
            throw OperacionException.noEncontrado("No existe el cliente con id " + id + ".");
        }
        return RestUtils.ok(cliente);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response crear(String body) throws SQLException, OperacionException {
        Cliente recibido = RestUtils.parse(body, Cliente.class);
        Cliente cliente = new Cliente(
                0,
                RestUtils.max(recibido.getNombre(), 100, "nombre"),
                RestUtils.max(recibido.getTelefono(), 20, "telefono"),
                RestUtils.optional(recibido.getCorreo(), 100, "correo"),
                RestUtils.text(recibido.getDireccion()),
                recibido.getFechaRegistro());
        return RestUtils.created(controller.insertar(cliente));
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response actualizar(@PathParam("id") String idTexto, String body)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (controller.buscarPorId(id) == null) {
            throw OperacionException.noEncontrado("No existe el cliente con id " + id + ".");
        }

        Cliente recibido = RestUtils.parse(body, Cliente.class);
        Cliente cliente = new Cliente(
                id,
                RestUtils.max(recibido.getNombre(), 100, "nombre"),
                RestUtils.max(recibido.getTelefono(), 20, "telefono"),
                RestUtils.optional(recibido.getCorreo(), 100, "correo"),
                RestUtils.text(recibido.getDireccion()),
                recibido.getFechaRegistro());

        if (!controller.actualizar(id, cliente)) {
            throw OperacionException.noEncontrado("No existe el cliente con id " + id + ".");
        }
        return RestUtils.ok(controller.buscarPorId(id));
    }

    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (!controller.eliminar(id)) {
            throw OperacionException.noEncontrado("No existe el cliente con id " + id + ".");
        }
        return RestUtils.ok(java.util.Map.of("result", "Cliente eliminado."));
    }
}
