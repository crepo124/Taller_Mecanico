package org.lasalle.model;

import java.time.LocalDateTime;

public class ActualizarOrdenRequest {

    private LocalDateTime fechaSalidaEstimada;
    private String observaciones;

    public ActualizarOrdenRequest() {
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
}
