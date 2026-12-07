package com.example.aurafitness.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "inscripciones")
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false, foreignKey = @ForeignKey(name = "fk_inscripcion_cliente"))
    private Cliente cliente;


    @ManyToOne(optional = false)
    @JoinColumn(name = "plan_id", nullable = false, foreignKey = @ForeignKey(name = "fk_inscripcion_plan"))
    private Plan plan;


    @Column(name = "fecha_inscripcion", nullable = false)
    private LocalDate fechaInscripcion;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoInscripcion estado;


    @Column(length = 250)
    private String observacion;


    public Inscripcion() {
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }


    public Plan getPlan() {
        return plan;
    }

    public void setPlan(Plan plan) {
        this.plan = plan;
    }


    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {

        this.fechaInscripcion = fechaInscripcion;
    }


    @Column(name="dias_contratados")
    private Integer diasContratados;

    public void fijarDuracion(Plan nuevo){
        if(diasContratados==null || plan==null || !plan.getId().equals(nuevo.getId())) diasContratados=nuevo.getDuracionDias();
    }

    public java.time.LocalDate getFechaVencimiento(){
        return fechaInscripcion != null && plan != null ? fechaInscripcion.plusDays(diasContratados==null?plan.getDuracionDias():diasContratados) : null;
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