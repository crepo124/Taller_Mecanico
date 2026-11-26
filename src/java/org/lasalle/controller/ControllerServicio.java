package org.lasalle.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.lasalle.model.Servicio;

public class ControllerServicio {

    private Connection abrir() throws SQLException {
        Connection conn = new ConnectionMysql().open();
        if (conn == null) {
            throw new SQLException("No fue posible abrir la conexión a la base de datos.");
        }
        return conn;
    }

    public List<Servicio> listar() throws SQLException {
        List<Servicio> servicios = new ArrayList<>();
        String sql = "SELECT id_servicio, nombre, descripcion, precio_base, "
                + "horas_estimadas FROM servicios ORDER BY id_servicio";

        try (Connection conn = abrir();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                servicios.add(mapear(rs));
            }
        }
        return servicios;
    }

    public Servicio buscarPorId(int id) throws SQLException {
        try (Connection conn = abrir()) {
            return buscarPorId(conn, id);
        }
    }

    public Servicio insertar(Servicio servicio) throws SQLException {
        String sql = "INSERT INTO servicios "
                + "(nombre, descripcion, precio_base, horas_estimadas) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = abrir()) {
            int id;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, servicio.getNombre());
                ps.setString(2, servicio.getDescripcion());
                ps.setBigDecimal(3, servicio.getPrecioBase());
                ps.setBigDecimal(4, servicio.getHorasEstimadas());

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No fue posible insertar el servicio.");
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se obtuvo el identificador del servicio insertado.");
                    }
                    id = keys.getInt(1);
                }
            }
            return buscarPorId(conn, id);
        }
    }

    public boolean actualizar(int id, Servicio servicio) throws SQLException {
        String sql = "UPDATE servicios SET nombre = ?, descripcion = ?, "
                + "precio_base = ?, horas_estimadas = ? WHERE id_servicio = ?";

        try (Connection conn = abrir()) {
            if (!existe(conn, id)) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, servicio.getNombre());
                ps.setString(2, servicio.getDescripcion());
                ps.setBigDecimal(3, servicio.getPrecioBase());
                ps.setBigDecimal(4, servicio.getHorasEstimadas());
                ps.setInt(5, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection conn = abrir()) {
            if (!existe(conn, id)) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM servicios WHERE id_servicio = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    private Servicio buscarPorId(Connection conn, int id) throws SQLException {
        String sql = "SELECT id_servicio, nombre, descripcion, precio_base, "
                + "horas_estimadas FROM servicios WHERE id_servicio = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private boolean existe(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM servicios WHERE id_servicio = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Servicio mapear(ResultSet rs) throws SQLException {
        return new Servicio(
                rs.getInt("id_servicio"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getBigDecimal("precio_base"),
                rs.getBigDecimal("horas_estimadas"));
    }
}
