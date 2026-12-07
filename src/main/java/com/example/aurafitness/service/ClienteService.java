package com.example.aurafitness.service;

import com.example.aurafitness.model.Cliente;
import com.example.aurafitness.repository.ClienteRepository;
import org.springframework.stereotype.Service;

import com.example.aurafitness.repository.InscripcionRepository;

import java.util.List;

@Service
public class ClienteService {

    private final InscripcionRepository inscripcionRepository;
    private final org.springframework.jdbc.core.JdbcTemplate db;
    private final ClienteRepository clienteRepository;


    public ClienteService(
            ClienteRepository clienteRepository,
            InscripcionRepository inscripcionRepository, org.springframework.jdbc.core.JdbcTemplate db) {
        this.db=db;

        this.clienteRepository = clienteRepository;
        this.inscripcionRepository = inscripcionRepository;
    }


    public List<Cliente> listarTodos() {

        return clienteRepository.findAll();
    }


    public Cliente buscarPorId(Long id) {

        return clienteRepository
                .findById(id)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "El cliente solicitado no existe."
                        )
                );
    }


    public Cliente guardar(Cliente cliente) {

        // NUEVO CLIENTE
        if (cliente.getId() == null) {

            if (clienteRepository
                    .existsByDni(cliente.getDni())) {

                throw new IllegalArgumentException(
                        "Ya existe un cliente con ese DNI."
                );
            }


            if (clienteRepository
                    .existsByCorreoIgnoreCase(
                            cliente.getCorreo())) {

                throw new IllegalArgumentException(
                        "Ya existe un cliente con ese correo."
                );
            }
        }


        // EDICIÓN
        else {

            if (clienteRepository
                    .existsByDniAndIdNot(
                            cliente.getDni(),
                            cliente.getId())) {

                throw new IllegalArgumentException(
                        "El DNI ya pertenece a otro cliente."
                );
            }


            if (clienteRepository
                    .existsByCorreoIgnoreCaseAndIdNot(
                            cliente.getCorreo(),
                            cliente.getId())) {

                throw new IllegalArgumentException(
                        "El correo ya pertenece a otro cliente."
                );
            }
        }


        return clienteRepository.save(cliente);
    }


    public void eliminar(Long id) {

        if (!clienteRepository.existsById(id)) {

            throw new IllegalArgumentException(
                    "El cliente que intenta eliminar no existe."
            );
        }

        if (inscripcionRepository.existsByCliente_Id(id)) {

            throw new IllegalArgumentException(
                    "No se puede eliminar el cliente porque tiene inscripciones registradas."
            );
        }

        if (Boolean.TRUE.equals(db.queryForObject("select exists(select 1 from cuenta where cliente_id=?)",Boolean.class,id))) {
            throw new IllegalArgumentException("Esta ficha tiene una cuenta vinculada. Puedes suspender el acceso desde Cuentas.");
        }
        clienteRepository.deleteById(id);
    }

    public List<Cliente> listarActivos() {

        return clienteRepository
                .findByActivoTrueOrderByApellidosAscNombresAsc();
    }

    public long contar() {

        return clienteRepository.count();
    }
}