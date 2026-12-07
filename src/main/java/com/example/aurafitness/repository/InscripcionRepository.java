package com.example.aurafitness.repository;

import com.example.aurafitness.model.EstadoInscripcion;
import com.example.aurafitness.model.Inscripcion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {


    List<Inscripcion> findAllByOrderByIdDesc();


    boolean existsByCliente_IdAndEstado(Long clienteId, EstadoInscripcion estado);


    boolean existsByCliente_IdAndEstadoAndIdNot(Long clienteId, EstadoInscripcion estado, Long id);


    boolean existsByCliente_Id(Long clienteId);


    boolean existsByPlan_Id(Long planId);
}