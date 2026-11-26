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
import java.time.Year;
import java.util.List;
import org.lasalle.controller.ControllerCliente;
import org.lasalle.controller.ControllerVehiculo;
import org.lasalle.controller.OperacionException;
import org.lasalle.model.Vehiculo;

@Path("vehiculos")
@Produces(MediaType.APPLICATION_JSON)
public class RestVehiculos {

    private final ControllerVehiculo controller = new ControllerVehiculo();
    private final ControllerCliente clienteController = new ControllerCliente();

    @GET
    public Response listar(@QueryParam("idCliente") String idClienteTexto)
            throws SQLException, OperacionException {
        Integer idCliente = null;
        if (idClienteTexto != null && !idClienteTexto.isBlank()) {
            idCliente = RestUtils.parseId(idClienteTexto, "idCliente");
        }
        List<Vehiculo> vehiculos = controller.listar(idCliente);
        return RestUtils.ok(vehiculos);
    }

    @GET
    @Path("{id}")
    public Response obtener(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        Vehiculo vehiculo = controller.buscarPorId(id);
        if (vehiculo == null) {
            throw OperacionException.noEncontrado("No existe el vehículo con id " + id + ".");
        }
        return RestUtils.ok(vehiculo);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response crear(String body) throws SQLException, OperacionException {
        Vehiculo recibido = RestUtils.parse(body, Vehiculo.class);
        Vehiculo vehiculo = validar(recibido, 0);
        return RestUtils.created(controller.insertar(vehiculo));
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response actualizar(@PathParam("id") String idTexto, String body)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (controller.buscarPorId(id) == null) {
            throw OperacionException.noEncontrado("No existe el vehículo con id " + id + ".");
        }

        Vehiculo recibido = RestUtils.parse(body, Vehiculo.class);
        Vehiculo vehiculo = validar(recibido, id);
        if (!controller.actualizar(id, vehiculo)) {
            throw OperacionException.noEncontrado("No existe el vehículo con id " + id + ".");
        }
        return RestUtils.ok(controller.buscarPorId(id));
    }

    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (!controller.eliminar(id)) {
            throw OperacionException.noEncontrado("No existe el vehículo con id " + id + ".");
        }
        return RestUtils.ok(java.util.Map.of("result", "Vehículo eliminado."));
    }

    private Vehiculo validar(Vehiculo recibido, int id)
            throws SQLException, OperacionException {
        int idCliente = RestUtils.requiredPositive(recibido.getIdCliente(), "idCliente");
        if (clienteController.buscarPorId(idCliente) == null) {
            throw OperacionException.noEncontrado(
                    "No existe el cliente con id " + idCliente + ".");
        }

        int anio = recibido.getAnio();
        int anioMaximo = Year.now().getValue() + 1;
        if (anio < 1950 || anio > anioMaximo) {
            throw OperacionException.validacion(
                    "El campo 'anio' debe estar entre 1950 y " + anioMaximo + ".");
        }

        return new Vehiculo(
                id,
                idCliente,
                RestUtils.max(recibido.getMarca(), 50, "marca"),
                RestUtils.max(recibido.getModelo(), 50, "modelo"),
                anio,
                RestUtils.max(recibido.getPlacas(), 15, "placas"),
                RestUtils.optional(recibido.getVin(), 17, "vin"),
                RestUtils.optionalNonNegative(recibido.getKilometraje(), "kilometraje"));
    }
}
