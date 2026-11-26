package org.lasalle.model;

import java.math.BigDecimal;

public class Refaccion {

    private int idRefaccion;
    private Integer idProveedor;
    private String codigo;
    private String nombre;
    private BigDecimal precioCosto;
    private BigDecimal precioVenta;
    private int stock;

    public Refaccion() {
    }

    public Refaccion(int idRefaccion, Integer idProveedor, String codigo,
            String nombre, BigDecimal precioCosto, BigDecimal precioVenta, int stock) {
        this.idRefaccion = idRefaccion;
        this.idProveedor = idProveedor;
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioCosto = precioCosto;
        this.precioVenta = precioVenta;
        this.stock = stock;
    }

    public int getIdRefaccion() {
        return idRefaccion;
    }

    public void setIdRefaccion(int idRefaccion) {
        this.idRefaccion = idRefaccion;
    }

    public Integer getIdProveedor() {
        return idProveedor;
    }

    public void setIdProveedor(Integer idProveedor) {
        this.idProveedor = idProveedor;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public BigDecimal getPrecioCosto() {
        return precioCosto;
    }

    public void setPrecioCosto(BigDecimal precioCosto) {
        this.precioCosto = precioCosto;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
