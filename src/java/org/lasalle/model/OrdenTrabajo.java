package org.lasalle.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrdenTrabajo {

    private int idOrden;
    private int idVehiculo;
    private String folio;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalidaEstimada;
    private LocalDateTime fechaSalidaReal;
    private String estado;
    private BigDecimal subtotal;
    private BigDecimal total;
    private String observaciones;

    public OrdenTrabajo() {
    }

    public OrdenTrabajo(int idOrden, int idVehiculo, String folio,
            LocalDateTime fechaIngreso, LocalDateTime fechaSalidaEstimada,
            LocalDateTime fechaSalidaReal, String estado, BigDecimal subtotal,
            BigDecimal total, String observaciones) {
        this.idOrden = idOrden;
        this.idVehiculo = idVehiculo;
        this.folio = folio;
        this.fechaIngreso = fechaIngreso;
        this.fechaSalidaEstimada = fechaSalidaEstimada;
        this.fechaSalidaReal = fechaSalidaReal;
        this.estado = estado;
        this.subtotal = subtotal;
        this.total = total;
        this.observaciones = observaciones;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public int getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(int idVehiculo) {
        this.idVehiculo = idVehiculo;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDateTime getFechaSalidaEstimada() {
        return fechaSalidaEstimada;
    }

    public void setFechaSalidaEstimada(LocalDateTime fechaSalidaEstimada) {
        this.fechaSalidaEstimada = fechaSalidaEstimada;
    }

    public LocalDateTime getFechaSalidaReal() {
        return fechaSalidaReal;
    }

    public void setFechaSalidaReal(LocalDateTime fechaSalidaReal) {
        this.fechaSalidaReal = fechaSalidaReal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
