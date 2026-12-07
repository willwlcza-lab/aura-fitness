package com.example.aurafitness.service;

import com.example.aurafitness.dto.InscripcionForm;
import com.example.aurafitness.model.Cliente;
import com.example.aurafitness.model.EstadoInscripcion;
import com.example.aurafitness.model.Inscripcion;
import com.example.aurafitness.model.Plan;
import com.example.aurafitness.repository.InscripcionRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InscripcionService {

    private final InscripcionRepository
            inscripcionRepository;

    private final ClienteService
            clienteService;

    private final PlanService
            planService;


    public InscripcionService(
            InscripcionRepository inscripcionRepository,
            ClienteService clienteService,
            PlanService planService) {

        this.inscripcionRepository =
                inscripcionRepository;

        this.clienteService =
                clienteService;

        this.planService =
                planService;
    }


    public List<Inscripcion> listarTodos() {

        return inscripcionRepository
                .findAllByOrderByIdDesc();
    }


    public Inscripcion buscarPorId(Long id) {

        return inscripcionRepository
                .findById(id)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "La inscripción solicitada no existe."
                        )
                );
    }


    public Inscripcion guardar(
            InscripcionForm form) {


        Cliente cliente =
                clienteService.buscarPorId(
                        form.getClienteId()
                );


        Plan plan =
                planService.buscarPorId(
                        form.getPlanId()
                );


        // REGLA 1
        if (!cliente.isActivo()) {

            throw new IllegalArgumentException(
                    "No se puede inscribir un cliente inactivo."
            );
        }


        // REGLA 2
        if (!plan.isActivo()) {

            throw new IllegalArgumentException(
                    "No se puede utilizar un plan inactivo."
            );
        }


        // REGLA 3:
        // un cliente no debe tener
        // dos inscripciones activas
        if (form.getEstado()
                == EstadoInscripcion.ACTIVA) {


            if (form.getId() == null) {

                boolean existeActiva =
                        inscripcionRepository
                                .existsByCliente_IdAndEstado(
                                        form.getClienteId(),
                                        EstadoInscripcion.ACTIVA
                                );


                if (existeActiva) {

                    throw new IllegalArgumentException(
                            "El cliente ya tiene una inscripción activa."
                    );
                }

            } else {

                boolean existeOtraActiva =
                        inscripcionRepository
                                .existsByCliente_IdAndEstadoAndIdNot(
                                        form.getClienteId(),
                                        EstadoInscripcion.ACTIVA,
                                        form.getId()
                                );


                if (existeOtraActiva) {

                    throw new IllegalArgumentException(
                            "El cliente ya tiene otra inscripción activa."
                    );
                }
            }
        }


        Inscripcion inscripcion;


        if (form.getId() == null) {

            inscripcion =
                    new Inscripcion();

        } else {

            inscripcion =
                    buscarPorId(form.getId());
        }


        inscripcion.setCliente(cliente);

        inscripcion.fijarDuracion(plan);
        inscripcion.setPlan(plan);

        inscripcion.setFechaInscripcion(
                form.getFechaInscripcion()
        );

        inscripcion.setEstado(
                form.getEstado()
        );

        inscripcion.setObservacion(
                form.getObservacion()
        );


        return inscripcionRepository
                .save(inscripcion);
    }


    public InscripcionForm obtenerFormulario(
            Long id) {


        Inscripcion inscripcion =
                buscarPorId(id);


        InscripcionForm form =
                new InscripcionForm();


        form.setId(
                inscripcion.getId()
        );

        form.setClienteId(
                inscripcion
                        .getCliente()
                        .getId()
        );

        form.setPlanId(
                inscripcion
                        .getPlan()
                        .getId()
        );

        form.setFechaInscripcion(
                inscripcion
                        .getFechaInscripcion()
        );

        form.setEstado(
                inscripcion
                        .getEstado()
        );

        form.setObservacion(
                inscripcion
                        .getObservacion()
        );


        return form;
    }


    public void eliminar(Long id) {

        if (!inscripcionRepository
                .existsById(id)) {

            throw new IllegalArgumentException(
                    "La inscripción no existe."
            );
        }


        inscripcionRepository
                .deleteById(id);
    }

    public long contar() {

        return inscripcionRepository.count();
    }
}