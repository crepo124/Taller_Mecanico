package org.lasalle.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NuevaOrdenRequest {

    private Integer idVehiculo;
    private LocalDateTime fechaSalidaEstimada;
    private String observaciones;
    private List<ServicioSolicitado> servicios = new ArrayList<>();
    private List<RefaccionSolicitada> refacciones = new ArrayList<>();

    public NuevaOrdenRequest() {
    }

    public Integer getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(Integer idVehiculo) {
        this.idVehiculo = idVehiculo;
    }

    public LocalDateTime getFechaSalidaEstimada() {
        return fechaSalidaEstimada;
    }

    public void setFechaSalidaEstimada(LocalDateTime fechaSalidaEstimada) {
        this.fechaSalidaEstimada = fechaSalidaEstimada;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public List<ServicioSolicitado> getServicios() {
        return servicios;
    }

    public void setServicios(List<ServicioSolicitado> servicios) {
        this.servicios = servicios;
    }

    public List<RefaccionSolicitada> getRefacciones() {
        return refacciones;
    }

    public void setRefacciones(List<RefaccionSolicitada> refacciones) {
        this.refacciones = refacciones;
    }

    public static class ServicioSolicitado {

        private Integer idServicio;

        public ServicioSolicitado() {
        }

        public Integer getIdServicio() {
            return idServicio;
        }

        public void setIdServicio(Integer idServicio) {
            this.idServicio = idServicio;
        }
    }

    public static class RefaccionSolicitada {

        private Integer idRefaccion;
        private Integer cantidad;

        public RefaccionSolicitada() {
        }

        public Integer getIdRefaccion() {
            return idRefaccion;
        }

        public void setIdRefaccion(Integer idRefaccion) {
            this.idRefaccion = idRefaccion;
        }

        public Integer getCantidad() {
            return cantidad;
        }

        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
        }
    }
}
