package org.lasalle.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.lasalle.model.ActualizarOrdenRequest;
import org.lasalle.model.Cliente;
import org.lasalle.model.DetalleRefaccion;
import org.lasalle.model.DetalleServicio;
import org.lasalle.model.NuevaOrdenRequest;
import org.lasalle.model.OrdenCompleta;
import org.lasalle.model.OrdenResumen;
import org.lasalle.model.OrdenTrabajo;
import org.lasalle.model.Vehiculo;

public class ControllerOrden {

    private static final BigDecimal IVA = new BigDecimal("1.16");

    private Connection abrir() throws SQLException {
        Connection conn = new ConnectionMysql().open();
        if (conn == null) {
            throw new SQLException("No fue posible abrir la conexión a la base de datos.");
        }
        return conn;
    }

    public List<OrdenResumen> listar(String estado, Integer idVehiculo) throws SQLException {
        List<OrdenResumen> ordenes = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT o.id_orden, o.folio, o.fecha_ingreso, o.estado, o.total, "
                + "v.marca, v.modelo, v.placas, c.nombre AS nombre_cliente "
                + "FROM ordenes_trabajo o "
                + "INNER JOIN vehiculos v ON v.id_vehiculo = o.id_vehiculo "
                + "INNER JOIN clientes c ON c.id_cliente = v.id_cliente "
                + "WHERE 1 = 1");
        List<Object> parametros = new ArrayList<>();

        if (estado != null && !estado.isBlank()) {
            sql.append(" AND o.estado = ?");
            parametros.add(estado.trim());
        }
        if (idVehiculo != null) {
            sql.append(" AND o.id_vehiculo = ?");
            parametros.add(idVehiculo);
        }
        sql.append(" ORDER BY o.fecha_ingreso DESC, o.id_orden DESC");

        try (Connection conn = abrir();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                Object valor = parametros.get(i);
                if (valor instanceof Integer) {
                    ps.setInt(i + 1, (Integer) valor);
                } else {
                    ps.setString(i + 1, (String) valor);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordenes.add(new OrdenResumen(
                            rs.getInt("id_orden"),
                            rs.getString("folio"),
                            rs.getObject("fecha_ingreso", LocalDateTime.class),
                            rs.getString("estado"),
                            rs.getBigDecimal("total"),
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getString("placas"),
                            rs.getString("nombre_cliente")));
                }
            }
        }
        return ordenes;
    }

    public OrdenCompleta buscarCompleta(int id) throws SQLException {
        try (Connection conn = abrir()) {
            return buscarCompleta(conn, id);
        }
    }

    public OrdenCompleta crear(NuevaOrdenRequest request)
            throws SQLException, OperacionException {
        if (request.getIdVehiculo() == null || request.getIdVehiculo() <= 0) {
            throw OperacionException.validacion("El idVehiculo es obligatorio y debe ser mayor que 0.");
        }

        List<NuevaOrdenRequest.ServicioSolicitado> servicios
                = request.getServicios() == null ? new ArrayList<>() : request.getServicios();
        List<NuevaOrdenRequest.RefaccionSolicitada> refacciones
                = request.getRefacciones() == null ? new ArrayList<>() : request.getRefacciones();

        Map<Integer, Integer> cantidadesRefacciones = new LinkedHashMap<>();
        for (NuevaOrdenRequest.RefaccionSolicitada item : refacciones) {
            if (item == null) {
                throw OperacionException.validacion(
                        "La lista de refacciones contiene un elemento nulo.");
            }
            if (item.getIdRefaccion() == null || item.getIdRefaccion() <= 0) {
                throw OperacionException.validacion(
                        "Cada refacción debe incluir un idRefaccion mayor que 0.");
            }
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw OperacionException.validacion(
                        "Cada refacción debe incluir una cantidad mayor que 0.");
            }
            int acumulada = cantidadesRefacciones.getOrDefault(item.getIdRefaccion(), 0)
                    + item.getCantidad();
            if (acumulada <= 0) {
                throw OperacionException.validacion("La cantidad total de una refacción es inválida.");
            }
            cantidadesRefacciones.put(item.getIdRefaccion(), acumulada);
        }

        try (Connection conn = abrir()) {
            conn.setAutoCommit(false);
            try {
                if (!existeVehiculo(conn, request.getIdVehiculo())) {
                    throw OperacionException.noEncontrado(
                            "No existe el vehículo con id " + request.getIdVehiculo() + ".");
                }

                BigDecimal subtotal = BigDecimal.ZERO;
                List<DetalleServicio> detallesServicios = new ArrayList<>();

                for (NuevaOrdenRequest.ServicioSolicitado item : servicios) {
                    if (item == null) {
                        throw OperacionException.validacion(
                                "La lista de servicios contiene un elemento nulo.");
                    }
                    if (item.getIdServicio() == null || item.getIdServicio() <= 0) {
                        throw OperacionException.validacion(
                                "Cada servicio debe incluir un idServicio mayor que 0.");
                    }
                    DetalleServicio detalle = cargarServicio(conn, item.getIdServicio());
                    subtotal = subtotal.add(detalle.getPrecioAplicado());
                    detallesServicios.add(detalle);
                }

                List<DetalleRefaccion> detallesRefacciones = new ArrayList<>();
                for (Map.Entry<Integer, Integer> entry : cantidadesRefacciones.entrySet()) {
                    DetalleRefaccion detalle = cargarRefaccion(
                            conn, entry.getKey(), entry.getValue());
                    subtotal = subtotal.add(
                            detalle.getPrecioUnitario().multiply(
                                    BigDecimal.valueOf(detalle.getCantidad())));
                    detallesRefacciones.add(detalle);
                }

                subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
                BigDecimal total = subtotal.multiply(IVA).setScale(2, RoundingMode.HALF_UP);

                int idOrden = insertarOrden(conn, request, subtotal, total);
                String folio = String.format(Locale.ROOT, "ORD-%03d", idOrden);
                actualizarFolio(conn, idOrden, folio);

                for (DetalleServicio detalle : detallesServicios) {
                    detalle.setIdOrden(idOrden);
                    insertarDetalleServicio(conn, detalle);
                }
                for (DetalleRefaccion detalle : detallesRefacciones) {
                    detalle.setIdOrden(idOrden);
                    insertarDetalleRefaccion(conn, detalle);
                    descontarStock(conn, detalle);
                }

                conn.commit();
                return buscarCompleta(conn, idOrden);
            } catch (SQLException | OperacionException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    public OrdenCompleta actualizar(int id, ActualizarOrdenRequest request)
            throws SQLException, OperacionException {
        try (Connection conn = abrir()) {
            if (!existeOrden(conn, id)) {
                throw OperacionException.noEncontrado(
                        "No existe la orden con id " + id + ".");
            }
            String sql = "UPDATE ordenes_trabajo SET fecha_salida_estimada = ?, "
                    + "observaciones = ? WHERE id_orden = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (request.getFechaSalidaEstimada() == null) {
                    ps.setNull(1, Types.TIMESTAMP);
                } else {
                    ps.setObject(1, request.getFechaSalidaEstimada());
                }
                ps.setString(2, request.getObservaciones());
                ps.setInt(3, id);
                ps.executeUpdate();
            }
            return buscarCompleta(conn, id);
        }
    }

    public OrdenCompleta cambiarEstado(int id, String estado)
            throws SQLException, OperacionException {
        try (Connection conn = abrir()) {
            if (!existeOrden(conn, id)) {
                throw OperacionException.noEncontrado(
                        "No existe la orden con id " + id + ".");
            }

            String sql = "Entregado".equals(estado)
                    ? "UPDATE ordenes_trabajo SET estado = ?, fecha_salida_real = NOW() "
                    + "WHERE id_orden = ?"
                    : "UPDATE ordenes_trabajo SET estado = ? WHERE id_orden = ?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, estado);
                ps.setInt(2, id);
                ps.executeUpdate();
            }
            return buscarCompleta(conn, id);
        }
    }

    public boolean eliminar(int id) throws SQLException, OperacionException {
        try (Connection conn = abrir()) {
            conn.setAutoCommit(false);
            try {
                if (!existeOrdenParaActualizar(conn, id)) {
                    throw OperacionException.noEncontrado(
                            "No existe la orden con id " + id + ".");
                }

                Map<Integer, Integer> cantidades = new LinkedHashMap<>();
                String sqlDetalles = "SELECT id_refaccion, SUM(cantidad) AS cantidad "
                        + "FROM orden_detalles_refacciones WHERE id_orden = ? "
                        + "GROUP BY id_refaccion";
                try (PreparedStatement ps = conn.prepareStatement(sqlDetalles)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            cantidades.put(rs.getInt("id_refaccion"), rs.getInt("cantidad"));
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE refacciones SET stock = stock + ? WHERE id_refaccion = ?")) {
                    for (Map.Entry<Integer, Integer> entry : cantidades.entrySet()) {
                        ps.setInt(1, entry.getValue());
                        ps.setInt(2, entry.getKey());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM ordenes_trabajo WHERE id_orden = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException | OperacionException | RuntimeException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    private int insertarOrden(Connection conn, NuevaOrdenRequest request,
            BigDecimal subtotal, BigDecimal total) throws SQLException {
        String sql = "INSERT INTO ordenes_trabajo "
                + "(id_vehiculo, folio, fecha_ingreso, fecha_salida_estimada, "
                + "fecha_salida_real, estado, subtotal, total, observaciones) "
                + "VALUES (?, ?, NOW(), ?, NULL, 'Recibido', ?, ?, ?)";
        String folioTemporal = "TMP-" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 16);

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, request.getIdVehiculo());
            ps.setString(2, folioTemporal);
            if (request.getFechaSalidaEstimada() == null) {
                ps.setNull(3, Types.TIMESTAMP);
            } else {
                ps.setObject(3, request.getFechaSalidaEstimada());
            }
            ps.setBigDecimal(4, subtotal);
            ps.setBigDecimal(5, total);
            ps.setString(6, request.getObservaciones());

            if (ps.executeUpdate() != 1) {
                throw new SQLException("No fue posible insertar la orden.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se obtuvo el identificador de la orden insertada.");
    }

    private void actualizarFolio(Connection conn, int idOrden, String folio) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE ordenes_trabajo SET folio = ? WHERE id_orden = ?")) {
            ps.setString(1, folio);
            ps.setInt(2, idOrden);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No fue posible asignar el folio de la orden.");
            }
        }
    }

    private DetalleServicio cargarServicio(Connection conn, int idServicio)
            throws SQLException, OperacionException {
        String sql = "SELECT nombre, precio_base FROM servicios WHERE id_servicio = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw OperacionException.noEncontrado(
                            "No existe el servicio con id " + idServicio + ".");
                }
                return new DetalleServicio(
                        0, 0, idServicio, rs.getBigDecimal("precio_base"),
                        rs.getString("nombre"));
            }
        }
    }

    private DetalleRefaccion cargarRefaccion(Connection conn, int idRefaccion, int cantidad)
            throws SQLException, OperacionException {
        String sql = "SELECT nombre, precio_venta, stock FROM refacciones "
                + "WHERE id_refaccion = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idRefaccion);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw OperacionException.noEncontrado(
                            "No existe la refacción con id " + idRefaccion + ".");
                }
                String nombre = rs.getString("nombre");
                int stock = rs.getInt("stock");
                if (stock < cantidad) {
                    throw OperacionException.conflicto(
                            "Stock insuficiente de '" + nombre + "': disponible " + stock
                            + ", solicitado " + cantidad + ".");
                }
                return new DetalleRefaccion(
                        0, 0, idRefaccion, cantidad,
                        rs.getBigDecimal("precio_venta"), nombre);
            }
        }
    }

    private void insertarDetalleServicio(Connection conn, DetalleServicio detalle)
            throws SQLException {
        String sql = "INSERT INTO orden_detalles_servicios "
                + "(id_orden, id_servicio, precio_aplicado) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detalle.getIdOrden());
            ps.setInt(2, detalle.getIdServicio());
            ps.setBigDecimal(3, detalle.getPrecioAplicado());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No fue posible insertar un detalle de servicio.");
            }
        }
    }

    private void insertarDetalleRefaccion(Connection conn, DetalleRefaccion detalle)
            throws SQLException {
        String sql = "INSERT INTO orden_detalles_refacciones "
                + "(id_orden, id_refaccion, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detalle.getIdOrden());
            ps.setInt(2, detalle.getIdRefaccion());
            ps.setInt(3, detalle.getCantidad());
            ps.setBigDecimal(4, detalle.getPrecioUnitario());
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No fue posible insertar un detalle de refacción.");
            }
        }
    }

    private void descontarStock(Connection conn, DetalleRefaccion detalle)
            throws SQLException, OperacionException {
        String sql = "UPDATE refacciones SET stock = stock - ? "
                + "WHERE id_refaccion = ? AND stock >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detalle.getCantidad());
            ps.setInt(2, detalle.getIdRefaccion());
            ps.setInt(3, detalle.getCantidad());
            if (ps.executeUpdate() != 1) {
                throw OperacionException.conflicto(
                        "Stock insuficiente de '" + detalle.getNombreRefaccion() + "'.");
            }
        }
    }

    private boolean existeVehiculo(Connection conn, int idVehiculo) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM vehiculos WHERE id_vehiculo = ?")) {
            ps.setInt(1, idVehiculo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existeOrden(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM ordenes_trabajo WHERE id_orden = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existeOrdenParaActualizar(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM ordenes_trabajo WHERE id_orden = ? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private OrdenCompleta buscarCompleta(Connection conn, int id) throws SQLException {
        OrdenTrabajo orden = null;
        String sqlOrden = "SELECT id_orden, id_vehiculo, folio, fecha_ingreso, "
                + "fecha_salida_estimada, fecha_salida_real, estado, subtotal, total, "
                + "observaciones FROM ordenes_trabajo WHERE id_orden = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlOrden)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    orden = new OrdenTrabajo(
                            rs.getInt("id_orden"),
                            rs.getInt("id_vehiculo"),
                            rs.getString("folio"),
                            rs.getObject("fecha_ingreso", LocalDateTime.class),
                            rs.getObject("fecha_salida_estimada", LocalDateTime.class),
                            rs.getObject("fecha_salida_real", LocalDateTime.class),
                            rs.getString("estado"),
                            rs.getBigDecimal("subtotal"),
                            rs.getBigDecimal("total"),
                            rs.getString("observaciones"));
                }
            }
        }
        if (orden == null) {
            return null;
        }

        Vehiculo vehiculo = null;
        Cliente cliente = null;
        String sqlVehiculo = "SELECT v.id_vehiculo, v.id_cliente, v.marca, v.modelo, v.anio, "
                + "v.placas, v.vin, v.kilometraje, c.nombre, c.telefono, c.correo, "
                + "c.direccion, c.fecha_registro "
                + "FROM vehiculos v INNER JOIN clientes c ON c.id_cliente = v.id_cliente "
                + "WHERE v.id_vehiculo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlVehiculo)) {
            ps.setInt(1, orden.getIdVehiculo());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    vehiculo = new Vehiculo(
                            rs.getInt("id_vehiculo"),
                            rs.getInt("id_cliente"),
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getInt("anio"),
                            rs.getString("placas"),
                            rs.getString("vin"),
                            rs.getObject("kilometraje", Integer.class));
                    cliente = new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo"),
                            rs.getString("direccion"),
                            rs.getObject("fecha_registro", LocalDateTime.class));
                }
            }
        }

        List<DetalleServicio> servicios = new ArrayList<>();
        String sqlServicios = "SELECT ds.id_orden_servicio, ds.id_orden, ds.id_servicio, "
                + "ds.precio_aplicado, s.nombre "
                + "FROM orden_detalles_servicios ds "
                + "INNER JOIN servicios s ON s.id_servicio = ds.id_servicio "
                + "WHERE ds.id_orden = ? ORDER BY ds.id_orden_servicio";
        try (PreparedStatement ps = conn.prepareStatement(sqlServicios)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    servicios.add(new DetalleServicio(
                            rs.getInt("id_orden_servicio"),
                            rs.getInt("id_orden"),
                            rs.getInt("id_servicio"),
                            rs.getBigDecimal("precio_aplicado"),
                            rs.getString("nombre")));
                }
            }
        }

        List<DetalleRefaccion> refacciones = new ArrayList<>();
        String sqlRefacciones = "SELECT dr.id_orden_refaccion, dr.id_orden, dr.id_refaccion, "
                + "dr.cantidad, dr.precio_unitario, r.nombre "
                + "FROM orden_detalles_refacciones dr "
                + "INNER JOIN refacciones r ON r.id_refaccion = dr.id_refaccion "
                + "WHERE dr.id_orden = ? ORDER BY dr.id_orden_refaccion";
        try (PreparedStatement ps = conn.prepareStatement(sqlRefacciones)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    refacciones.add(new DetalleRefaccion(
                            rs.getInt("id_orden_refaccion"),
                            rs.getInt("id_orden"),
                            rs.getInt("id_refaccion"),
                            rs.getInt("cantidad"),
                            rs.getBigDecimal("precio_unitario"),
                            rs.getString("nombre")));
                }
            }
        }

        return new OrdenCompleta(orden, vehiculo, cliente, servicios, refacciones);
    }
}
