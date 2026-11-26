package org.lasalle.model;

import java.util.List;

public class OrdenCompleta {

    private OrdenTrabajo orden;
    private Vehiculo vehiculo;
    private Cliente cliente;
    private List<DetalleServicio> servicios;
    private List<DetalleRefaccion> refacciones;

    public OrdenCompleta() {
    }

    public OrdenCompleta(OrdenTrabajo orden, Vehiculo vehiculo, Cliente cliente,
            List<DetalleServicio> servicios, List<DetalleRefaccion> refacciones) {
        this.orden = orden;
        this.vehiculo = vehiculo;
        this.cliente = cliente;
        this.servicios = servicios;
        this.refacciones = refacciones;
    }

    public OrdenTrabajo getOrden() {
        return orden;
    }

    public void setOrden(OrdenTrabajo orden) {
        this.orden = orden;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public List<DetalleServicio> getServicios() {
        return servicios;
    }

    public void setServicios(List<DetalleServicio> servicios) {
        this.servicios = servicios;
    }

    public List<DetalleRefaccion> getRefacciones() {
        return refacciones;
    }

    public void setRefacciones(List<DetalleRefaccion> refacciones) {
        this.refacciones = refacciones;
    }
}
