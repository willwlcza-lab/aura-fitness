package com.example.aurafitness.security;

import jakarta.validation.constraints.*;

public class PerfilForm {
    @NotBlank @Size(min=2,max=60) private String nombres;
    @NotBlank @Size(min=2,max=60) private String apellidos;
    @NotBlank @jakarta.validation.constraints.Pattern(regexp="\\d{8}") private String dni;
    @NotBlank @jakarta.validation.constraints.Pattern(regexp="\\d{9}") private String telefono;
    @NotBlank @Pattern(regexp="Mujer|Hombre|No especificar") private String genero;
    @NotNull @Min(12) @Max(100) private Integer edad;
    @NotNull @DecimalMin("25.0") @DecimalMax("300.0") private java.math.BigDecimal peso;
    public String getNombres(){return nombres;} public void setNombres(String v){nombres=v==null?null:v.trim();}
    public String getApellidos(){return apellidos;} public void setApellidos(String v){apellidos=v==null?null:v.trim();}
    public String getDni(){return dni;} public void setDni(String v){dni=v;}
    public String getTelefono(){return telefono;} public void setTelefono(String v){telefono=v;}
    public String getGenero(){return genero;} public void setGenero(String v){genero=v;}
    public Integer getEdad(){return edad;} public void setEdad(Integer v){edad=v;}
    public java.math.BigDecimal getPeso(){return peso;} public void setPeso(java.math.BigDecimal v){peso=v;}
}
