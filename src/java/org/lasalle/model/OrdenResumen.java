package org.lasalle.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrdenResumen {

    private int idOrden;
    private String folio;
    private LocalDateTime fechaIngreso;
    private String estado;
    private BigDecimal total;
    private String marca;
    private String modelo;
    private String placas;
    private String nombreCliente;

    public OrdenResumen() {
    }

    public OrdenResumen(int idOrden, String folio, LocalDateTime fechaIngreso,
            String estado, BigDecimal total, String marca, String modelo,
            String placas, String nombreCliente) {
        this.idOrden = idOrden;
        this.folio = folio;
        this.fechaIngreso = fechaIngreso;
        this.estado = estado;
        this.total = total;
        this.marca = marca;
        this.modelo = modelo;
        this.placas = placas;
        this.nombreCliente = nombreCliente;
    }

    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getPlacas() {
        return placas;
    }

    public void setPlacas(String placas) {
        this.placas = placas;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }
}
