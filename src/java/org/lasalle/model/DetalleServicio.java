package org.lasalle.model;

import java.math.BigDecimal;

public class DetalleServicio {

    private int idOrdenServicio;
    private int idOrden;
    private int idServicio;
    private BigDecimal precioAplicado;
    private String nombreServicio;

    public DetalleServicio() {
    }

    public DetalleServicio(int idOrdenServicio, int idOrden, int idServicio,
            BigDecimal precioAplicado, String nombreServicio) {
        this.idOrdenServicio = idOrdenServicio;
        this.idOrden = idOrden;
        this.idServicio = idServicio;
        this.precioAplicado = precioAplicado;
        this.nombreServicio = nombreServicio;
    }

    public int getIdOrdenServicio() {
        return idOrdenServicio;
    }

    public void setIdOrdenServicio(int idOrdenServicio) {
        this.idOrdenServicio = idOrdenServicio;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public BigDecimal getPrecioAplicado() {
        return precioAplicado;
    }

    public void setPrecioAplicado(BigDecimal precioAplicado) {
        this.precioAplicado = precioAplicado;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }
}
