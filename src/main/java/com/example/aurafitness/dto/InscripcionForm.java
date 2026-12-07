package com.example.aurafitness.dto;

import com.example.aurafitness.model.EstadoInscripcion;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class InscripcionForm {

    private Long id;


    @NotNull(message = "Debe seleccionar un cliente")
    private Long clienteId;


    @NotNull(message = "Debe seleccionar un plan")
    private Long planId;


    @NotNull(message = "La fecha es obligatoria")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInscripcion;


    @NotNull(message = "Debe seleccionar un estado")
    private EstadoInscripcion estado;


    @Size(max = 250, message = "La observación no puede superar los 250 caracteres")
    private String observacion;


    public InscripcionForm() {

        this.fechaInscripcion = LocalDate.now();

        this.estado = EstadoInscripcion.ACTIVA;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }


    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }


    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {

        this.fechaInscripcion = fechaInscripcion;
    }


    public EstadoInscripcion getEstado() {
        return estado;
    }

    public void setEstado(EstadoInscripcion estado) {

        this.estado = estado;
    }


    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {

        this.observacion = observacion;
    }
}