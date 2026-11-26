package org.lasalle.controller;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.lasalle.model.Vehiculo;

public class ControllerVehiculo {

    private Connection abrir() throws SQLException {
        Connection conn = new ConnectionMysql().open();
        if (conn == null) {
            throw new SQLException("No fue posible abrir la conexión a la base de datos.");
        }
        return conn;
    }

    public List<Vehiculo> listar(Integer idCliente) throws SQLException {
        List<Vehiculo> vehiculos = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_vehiculo, id_cliente, marca, modelo, anio, placas, vin, "
                + "kilometraje FROM vehiculos");
        if (idCliente != null) {
            sql.append(" WHERE id_cliente = ?");
        }
        sql.append(" ORDER BY id_vehiculo");

        try (Connection conn = abrir();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (idCliente != null) {
                ps.setInt(1, idCliente);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehiculos.add(mapear(rs));
                }
            }
        }
        return vehiculos;
    }

    public Vehiculo buscarPorId(int id) throws SQLException {
        try (Connection conn = abrir()) {
            return buscarPorId(conn, id);
        }
    }

    public Vehiculo insertar(Vehiculo vehiculo) throws SQLException {
        String sql = "INSERT INTO vehiculos "
                + "(id_cliente, marca, modelo, anio, placas, vin, kilometraje) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = abrir()) {
            int id;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, vehiculo.getIdCliente());
                ps.setString(2, vehiculo.getMarca());
                ps.setString(3, vehiculo.getModelo());
                ps.setInt(4, vehiculo.getAnio());
                ps.setString(5, vehiculo.getPlacas());
                ps.setString(6, vehiculo.getVin());
                if (vehiculo.getKilometraje() == null) {
                    ps.setNull(7, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(7, vehiculo.getKilometraje());
                }

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No fue posible insertar el vehículo.");
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se obtuvo el identificador del vehículo insertado.");
                    }
                    id = keys.getInt(1);
                }
            }
            return buscarPorId(conn, id);
        }
    }

    public boolean actualizar(int id, Vehiculo vehiculo) throws SQLException {
        String sql = "UPDATE vehiculos SET id_cliente = ?, marca = ?, modelo = ?, "
                + "anio = ?, placas = ?, vin = ?, kilometraje = ? WHERE id_vehiculo = ?";

        try (Connection conn = abrir()) {
            if (!existe(conn, id)) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, vehiculo.getIdCliente());
                ps.setString(2, vehiculo.getMarca());
                ps.setString(3, vehiculo.getModelo());
                ps.setInt(4, vehiculo.getAnio());
                ps.setString(5, vehiculo.getPlacas());
                ps.setString(6, vehiculo.getVin());
                if (vehiculo.getKilometraje() == null) {
                    ps.setNull(7, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(7, vehiculo.getKilometraje());
                }
                ps.setInt(8, id);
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
                    "DELETE FROM vehiculos WHERE id_vehiculo = ?")) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        }
    }

    private Vehiculo buscarPorId(Connection conn, int id) throws SQLException {
        String sql = "SELECT id_vehiculo, id_cliente, marca, modelo, anio, placas, vin, "
                + "kilometraje FROM vehiculos WHERE id_vehiculo = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    private boolean existe(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM vehiculos WHERE id_vehiculo = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Vehiculo mapear(ResultSet rs) throws SQLException {
        return new Vehiculo(
                rs.getInt("id_vehiculo"),
                rs.getInt("id_cliente"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getInt("anio"),
                rs.getString("placas"),
                rs.getString("vin"),
                rs.getObject("kilometraje", Integer.class));
    }
}
