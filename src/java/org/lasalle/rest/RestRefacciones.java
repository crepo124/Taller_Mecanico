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
import org.lasalle.controller.ControllerProveedor;
import org.lasalle.controller.ControllerRefaccion;
import org.lasalle.controller.OperacionException;
import org.lasalle.model.Refaccion;

@Path("refacciones")
@Produces(MediaType.APPLICATION_JSON)
public class RestRefacciones {

    private final ControllerRefaccion controller = new ControllerRefaccion();
    private final ControllerProveedor proveedorController = new ControllerProveedor();

    @GET
    public Response listar(@QueryParam("stockBajo") String stockBajoTexto)
            throws SQLException, OperacionException {
        int stockBajo = 5;
        if (stockBajoTexto != null && !stockBajoTexto.isBlank()) {
            stockBajo = parseStockBajo(stockBajoTexto);
        }
        List<Refaccion> refacciones = controller.listar(stockBajo);
        return RestUtils.ok(refacciones);
    }

    @GET
    @Path("{id}")
    public Response obtener(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        Refaccion refaccion = controller.buscarPorId(id);
        if (refaccion == null) {
            throw OperacionException.noEncontrado("No existe la refacción con id " + id + ".");
        }
        return RestUtils.ok(refaccion);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response crear(String body) throws SQLException, OperacionException {
        Refaccion recibida = RestUtils.parse(body, Refaccion.class);
        Refaccion refaccion = validar(recibida, 0);
        return RestUtils.created(controller.insertar(refaccion));
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response actualizar(@PathParam("id") String idTexto, String body)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (controller.buscarPorId(id) == null) {
            throw OperacionException.noEncontrado("No existe la refacción con id " + id + ".");
        }

        Refaccion recibida = RestUtils.parse(body, Refaccion.class);
        Refaccion refaccion = validar(recibida, id);
        if (!controller.actualizar(id, refaccion)) {
            throw OperacionException.noEncontrado("No existe la refacción con id " + id + ".");
        }
        return RestUtils.ok(controller.buscarPorId(id));
    }

    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        if (!controller.eliminar(id)) {
            throw OperacionException.noEncontrado("No existe la refacción con id " + id + ".");
        }
        return RestUtils.ok(java.util.Map.of("result", "Refacción eliminada."));
    }

    private Refaccion validar(Refaccion recibida, int id)
            throws SQLException, OperacionException {
        Integer idProveedor = recibida.getIdProveedor();
        if (idProveedor != null) {
            if (idProveedor <= 0) {
                throw OperacionException.validacion(
                        "El campo 'idProveedor' debe ser mayor que 0.");
            }
            if (proveedorController.buscarPorId(idProveedor) == null) {
                throw OperacionException.noEncontrado(
                        "No existe el proveedor con id " + idProveedor + ".");
            }
        }

        return new Refaccion(
                id,
                idProveedor,
                RestUtils.max(recibida.getCodigo(), 50, "codigo"),
                RestUtils.max(recibida.getNombre(), 100, "nombre"),
                RestUtils.optionalPositive(recibida.getPrecioCosto(), "precioCosto"),
                RestUtils.requiredPositive(recibida.getPrecioVenta(), "precioVenta"),
                RestUtils.requiredNonNegative(recibida.getStock(), "stock"));
    }

    private int parseStockBajo(String valor) throws OperacionException {
        try {
            int numero = Integer.parseInt(valor.trim());
            if (numero < 0) {
                throw new NumberFormatException();
            }
            return numero;
        } catch (NumberFormatException ex) {
            throw OperacionException.validacion(
                    "El parámetro 'stockBajo' debe ser un número entero mayor o igual a 0.");
        }
    }
}
