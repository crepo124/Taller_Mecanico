package org.lasalle.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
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
import java.util.Set;
import org.lasalle.controller.ControllerOrden;
import org.lasalle.controller.OperacionException;
import org.lasalle.model.ActualizarOrdenRequest;
import org.lasalle.model.EstadoRequest;
import org.lasalle.model.NuevaOrdenRequest;
import org.lasalle.model.OrdenCompleta;
import org.lasalle.model.OrdenResumen;

@Path("ordenes")
@Produces(MediaType.APPLICATION_JSON)
public class RestOrdenes {

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
            "Recibido", "En Proceso", "Listo", "Entregado");

    private final ControllerOrden controller = new ControllerOrden();

    @GET
    public Response listar(@QueryParam("estado") String estado,
            @QueryParam("idVehiculo") String idVehiculoTexto)
            throws SQLException, OperacionException {
        Integer idVehiculo = null;
        if (idVehiculoTexto != null && !idVehiculoTexto.isBlank()) {
            idVehiculo = RestUtils.parseId(idVehiculoTexto, "idVehiculo");
        }
        List<OrdenResumen> ordenes = controller.listar(estado, idVehiculo);
        return RestUtils.ok(ordenes);
    }

    @GET
    @Path("{id}")
    public Response obtener(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        OrdenCompleta orden = controller.buscarCompleta(id);
        if (orden == null) {
            throw OperacionException.noEncontrado("No existe la orden con id " + id + ".");
        }
        return RestUtils.ok(orden);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response crear(String body) throws SQLException, OperacionException {
        NuevaOrdenRequest request = RestUtils.parse(body, NuevaOrdenRequest.class);
        request.setObservaciones(RestUtils.text(request.getObservaciones()));
        OrdenCompleta orden = controller.crear(request);
        return RestUtils.created(orden);
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response actualizar(@PathParam("id") String idTexto, String body)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        ActualizarOrdenRequest request = RestUtils.parse(
                body, ActualizarOrdenRequest.class);
        request.setObservaciones(RestUtils.text(request.getObservaciones()));
        return RestUtils.ok(controller.actualizar(id, request));
    }

    @PATCH
    @Path("{id}/estado")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response cambiarEstado(@PathParam("id") String idTexto, String body)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        EstadoRequest request = RestUtils.parse(body, EstadoRequest.class);
        String estado = RestUtils.required(request.getEstado(), "estado");

        if (!ESTADOS_VALIDOS.contains(estado)) {
            throw OperacionException.validacion(
                    "Estado inválido. Valores permitidos: Recibido, En Proceso, "
                    + "Listo, Entregado.");
        }
        return RestUtils.ok(controller.cambiarEstado(id, estado));
    }

    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") String idTexto)
            throws SQLException, OperacionException {
        int id = RestUtils.parseId(idTexto, "id");
        controller.eliminar(id);
        return RestUtils.ok(java.util.Map.of(
                "result", "Orden eliminada y stock restaurado."));
    }
}
