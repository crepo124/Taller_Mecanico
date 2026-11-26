package org.lasalle.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.lasalle.model.Proveedor;

public class ControllerProveedor {

    private Connection abrir() throws SQLException {
        Connection conn = new ConnectionMysql().open();
        if (conn == null) {
            throw new SQLException("No fue posible abrir la conexión a la base de datos.");
        }
        return conn;
    }

    public List<Proveedor> listar() throws SQLException {
        List<Proveedor> proveedores = new ArrayList<>();
        String sql = "SELECT id_proveedor, nombre, representante, telefono, correo, "
                + "direccion FROM proveedores ORDER BY id_proveedor";

        try (Connection conn = abrir();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                proveedores.add(mapear(rs));
            }
        }
        return proveedores;
    }

    public Proveedor buscarPorId(int id) throws SQLException {
        try (Connection conn = abrir()) {
            return buscarPorId(conn, id);
        }
    }

    public Proveedor insertar(Proveedor proveedor) throws SQLException {
        String sql = "INSERT INTO proveedores "
                + "(nombre, representante, telefono, correo, direccion) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = abrir()) {
            int id;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, proveedor.getNombre());
                ps.setString(2, proveedor.getRepresentante());
                ps.setString(3, proveedor.getTelefono());
                ps.setString(4, proveedor.getCorreo());
                ps.setString(5, proveedor.getDireccion());

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No fue posible insertar el proveedor.");
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se obtuvo el identificador del proveedor insertado.");
                    }
                    id = keys.getInt(1);
                }
            }
            return buscarPorId(conn, id);
        }
    }

    public boolean actualizar(int id, Proveedor proveedor) throws SQLException {
        String sql = "UPDATE proveedores SET nombre = ?, representante = ?, telefono = ?, "
                + "correo = ?, direccion = ? WHERE id_proveedor = ?";

        try (Connection conn = abrir()) {
            if (!existe(conn, id)) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, proveedor.getNombre());
                ps.setString(2, proveedor.getRepresentante());
                ps.setString(3, proveedor.getTelefono());
                ps.setString(4, proveedor.getCorreo());
                ps.setString(5, proveedor.getDireccion());
                ps.setInt(6, id);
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
                    "DELETE FROM proveedores WHERE id_proveedor = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    private Proveedor buscarPorId(Connection conn, int id) throws SQLException {
        String sql = "SELECT id_proveedor, nombre, representante, telefono, correo, "
                + "direccion FROM proveedores WHERE id_proveedor = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private boolean existe(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM proveedores WHERE id_proveedor = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Proveedor mapear(ResultSet rs) throws SQLException {
        return new Proveedor(
                rs.getInt("id_proveedor"),
                rs.getString("nombre"),
                rs.getString("representante"),
                rs.getString("telefono"),
                rs.getString("correo"),
                rs.getString("direccion"));
    }
}
