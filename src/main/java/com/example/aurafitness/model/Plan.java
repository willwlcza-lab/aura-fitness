package com.example.aurafitness.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "planes")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del plan es obligatorio")
    @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres")
    @Column(nullable = false, unique = true, length = 60)
    private String nombre;

    @DecimalMin(value = "1.00", message = "El precio debe ser mayor a cero")
    @Column(nullable = false)
    private double precio;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 250, message = "La descripción no puede superar los 250 caracteres")
    @Column(nullable = false, length = 250)
    private String descripcion;

    @NotBlank(message = "El beneficio 1 es obligatorio")
    private String beneficio1;

    @NotBlank(message = "El beneficio 2 es obligatorio")
    private String beneficio2;

    @NotBlank(message = "El beneficio 3 es obligatorio")
    private String beneficio3;

    @Column(nullable = false)
    private boolean activo = true;

    @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(365)
    @org.hibernate.annotations.ColumnDefault("30")
    @Column(name="duracion_dias", nullable=false)
    private int duracionDias = 30;


    // JPA necesita constructor vacío
    public Plan() {
    }


    public Plan(String nombre, double precio, String descripcion, String beneficio1, String beneficio2, String beneficio3) {

        this.nombre = nombre;
        this.precio = precio;
        this.descripcion = descripcion;
        this.beneficio1 = beneficio1;
        this.beneficio2 = beneficio2;
        this.beneficio3 = beneficio3;
        this.activo = true;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getBeneficio1() {
        return beneficio1;
    }

    public void setBeneficio1(String beneficio1) {
        this.beneficio1 = beneficio1;
    }

    public String getBeneficio2() {
        return beneficio2;
    }

    public void setBeneficio2(String beneficio2) {
        this.beneficio2 = beneficio2;
    }

    public String getBeneficio3() {
        return beneficio3;
    }

    public void setBeneficio3(String beneficio3) {
        this.beneficio3 = beneficio3;
    }

    public int getDuracionDias(){ return duracionDias; }
    public void setDuracionDias(int d){ duracionDias=d; }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}