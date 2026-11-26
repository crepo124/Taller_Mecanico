package org.lasalle.model;

import java.math.BigDecimal;

public class DetalleRefaccion {

    private int idOrdenRefaccion;
    private int idOrden;
    private int idRefaccion;
    private int cantidad;
    private BigDecimal precioUnitario;
    private String nombreRefaccion;

    public DetalleRefaccion() {
    }

    public DetalleRefaccion(int idOrdenRefaccion, int idOrden, int idRefaccion,
            int cantidad, BigDecimal precioUnitario, String nombreRefaccion) {
        this.idOrdenRefaccion = idOrdenRefaccion;
        this.idOrden = idOrden;
        this.idRefaccion = idRefaccion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.nombreRefaccion = nombreRefaccion;
    }

    public int getIdOrdenRefaccion() {
        return idOrdenRefaccion;
    }

    public void setIdOrdenRefaccion(int idOrdenRefaccion) {
        this.idOrdenRefaccion = idOrdenRefaccion;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public int getIdRefaccion() {
        return idRefaccion;
    }

    public void setIdRefaccion(int idRefaccion) {
        this.idRefaccion = idRefaccion;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public String getNombreRefaccion() {
        return nombreRefaccion;
    }

    public void setNombreRefaccion(String nombreRefaccion) {
        this.nombreRefaccion = nombreRefaccion;
    }
}
