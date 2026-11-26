package org.lasalle.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import org.lasalle.model.Cliente;

public class ControllerCliente {

    private Connection abrir() throws SQLException {
        Connection conn = new ConnectionMysql().open();
        if (conn == null) {
            throw new SQLException("No fue posible abrir la conexión a la base de datos.");
        }
        return conn;
    }

    public List<Cliente> listar(String buscar) throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_cliente, nombre, telefono, correo, direccion, fecha_registro "
                + "FROM clientes");
        boolean filtrar = buscar != null && !buscar.isBlank();
        if (filtrar) {
            sql.append(" WHERE nombre LIKE ? OR telefono LIKE ?");
        }
        sql.append(" ORDER BY id_cliente");

        try (Connection conn = abrir();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (filtrar) {
                String patron = "%" + buscar.trim() + "%";
                ps.setString(1, patron);
                ps.setString(2, patron);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapear(rs));
                }
            }
        }
        return clientes;
    }

    public Cliente buscarPorId(int id) throws SQLException {
        try (Connection conn = abrir()) {
            return buscarPorId(conn, id);
        }
    }

    public Cliente insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes "
                + "(nombre, telefono, correo, direccion, fecha_registro) "
                + "VALUES (?, ?, ?, ?, COALESCE(?, NOW()))";

        try (Connection conn = abrir()) {
            int id;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, cliente.getNombre());
                ps.setString(2, cliente.getTelefono());
                ps.setString(3, cliente.getCorreo());
                ps.setString(4, cliente.getDireccion());
                if (cliente.getFechaRegistro() == null) {
                    ps.setNull(5, Types.TIMESTAMP);
                } else {
                    ps.setObject(5, cliente.getFechaRegistro());
                }

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No fue posible insertar el cliente.");
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se obtuvo el identificador del cliente insertado.");
                    }
                    id = keys.getInt(1);
                }
            }
            return buscarPorId(conn, id);
        }
    }

    public boolean actualizar(int id, Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre = ?, telefono = ?, correo = ?, "
                + "direccion = ?, fecha_registro = COALESCE(?, fecha_registro) "
                + "WHERE id_cliente = ?";

        try (Connection conn = abrir()) {
            if (!existe(conn, id)) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cliente.getNombre());
                ps.setString(2, cliente.getTelefono());
                ps.setString(3, cliente.getCorreo());
                ps.setString(4, cliente.getDireccion());
                if (cliente.getFechaRegistro() == null) {
                    ps.setNull(5, Types.TIMESTAMP);
                } else {
                    ps.setObject(5, cliente.getFechaRegistro());
                }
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
                    "DELETE FROM clientes WHERE id_cliente = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    private Cliente buscarPorId(Connection conn, int id) throws SQLException {
        String sql = "SELECT id_cliente, nombre, telefono, correo, direccion, fecha_registro "
                + "FROM clientes WHERE id_cliente = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private boolean existe(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM clientes WHERE id_cliente = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("nombre"),
                rs.getString("telefono"),
                rs.getString("correo"),
                rs.getString("direccion"),
                rs.getObject("fecha_registro", java.time.LocalDateTime.class));
    }
}
