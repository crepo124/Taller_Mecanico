package org.lasalle.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import org.lasalle.model.Refaccion;

public class ControllerRefaccion {

    private Connection abrir() throws SQLException {
        Connection conn = new ConnectionMysql().open();
        if (conn == null) {
            throw new SQLException("No fue posible abrir la conexión a la base de datos.");
        }
        return conn;
    }

    public List<Refaccion> listar(Integer stockBajo) throws SQLException {
        List<Refaccion> refacciones = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_refaccion, id_proveedor, codigo, nombre, precio_costo, "
                + "precio_venta, stock FROM refacciones");
        if (stockBajo != null) {
            sql.append(" WHERE stock <= ?");
        }
        sql.append(" ORDER BY id_refaccion");

        try (Connection conn = abrir();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (stockBajo != null) {
                ps.setInt(1, stockBajo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    refacciones.add(mapear(rs));
                }
            }
        }
        return refacciones;
    }

    public Refaccion buscarPorId(int id) throws SQLException {
        try (Connection conn = abrir()) {
            return buscarPorId(conn, id);
        }
    }

    public Refaccion insertar(Refaccion refaccion) throws SQLException {
        String sql = "INSERT INTO refacciones "
                + "(id_proveedor, codigo, nombre, precio_costo, precio_venta, stock) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = abrir()) {
            int id;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                if (refaccion.getIdProveedor() == null) {
                    ps.setNull(1, Types.INTEGER);
                } else {
                    ps.setInt(1, refaccion.getIdProveedor());
                }
                ps.setString(2, refaccion.getCodigo());
                ps.setString(3, refaccion.getNombre());
                ps.setBigDecimal(4, refaccion.getPrecioCosto());
                ps.setBigDecimal(5, refaccion.getPrecioVenta());
                ps.setInt(6, refaccion.getStock());

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No fue posible insertar la refacción.");
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se obtuvo el identificador de la refacción insertada.");
                    }
                    id = keys.getInt(1);
                }
            }
            return buscarPorId(conn, id);
        }
    }

    public boolean actualizar(int id, Refaccion refaccion) throws SQLException {
        String sql = "UPDATE refacciones SET id_proveedor = ?, codigo = ?, nombre = ?, "
                + "precio_costo = ?, precio_venta = ?, stock = ? WHERE id_refaccion = ?";

        try (Connection conn = abrir()) {
            if (!existe(conn, id)) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (refaccion.getIdProveedor() == null) {
                    ps.setNull(1, Types.INTEGER);
                } else {
                    ps.setInt(1, refaccion.getIdProveedor());
                }
                ps.setString(2, refaccion.getCodigo());
                ps.setString(3, refaccion.getNombre());
                ps.setBigDecimal(4, refaccion.getPrecioCosto());
                ps.setBigDecimal(5, refaccion.getPrecioVenta());
                ps.setInt(6, refaccion.getStock());
                ps.setInt(7, id);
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
                    "DELETE FROM refacciones WHERE id_refaccion = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    private Refaccion buscarPorId(Connection conn, int id) throws SQLException {
        String sql = "SELECT id_refaccion, id_proveedor, codigo, nombre, precio_costo, "
                + "precio_venta, stock FROM refacciones WHERE id_refaccion = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private boolean existe(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM refacciones WHERE id_refaccion = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Refaccion mapear(ResultSet rs) throws SQLException {
        return new Refaccion(
                rs.getInt("id_refaccion"),
                rs.getObject("id_proveedor", Integer.class),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getBigDecimal("precio_costo"),
                rs.getBigDecimal("precio_venta"),
                rs.getInt("stock"));
    }
}
