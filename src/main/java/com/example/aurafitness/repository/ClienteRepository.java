package com.example.aurafitness.repository;

import com.example.aurafitness.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByDni(String dni);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByDniAndIdNot(String dni, Long id);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    List<Cliente> findByActivoTrueOrderByApellidosAscNombresAsc();
}