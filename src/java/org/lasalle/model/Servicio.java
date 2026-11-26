package org.lasalle.model;

import java.math.BigDecimal;

public class Servicio {

    private int idServicio;
    private String nombre;
    private String descripcion;
    private BigDecimal precioBase;
    private BigDecimal horasEstimadas;

    public Servicio() {
    }

    public Servicio(int idServicio, String nombre, String descripcion,
            BigDecimal precioBase, BigDecimal horasEstimadas) {
        this.idServicio = idServicio;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioBase = precioBase;
        this.horasEstimadas = horasEstimadas;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    public BigDecimal getHorasEstimadas() {
        return horasEstimadas;
    }

    public void setHorasEstimadas(BigDecimal horasEstimadas) {
        this.horasEstimadas = horasEstimadas;
    }
}
