package com.example.aurafitness.service;

import com.example.aurafitness.model.Plan;
import com.example.aurafitness.repository.PlanRepository;
import org.springframework.stereotype.Service;

import com.example.aurafitness.repository.InscripcionRepository;

import java.util.List;

@Service
public class PlanService {

    private final InscripcionRepository inscripcionRepository;
    private final PlanRepository planRepository;

    public PlanService(
            PlanRepository planRepository,
            InscripcionRepository inscripcionRepository) {

        this.planRepository = planRepository;
        this.inscripcionRepository = inscripcionRepository;
    }


    public List<Plan> listarTodos() {

        return planRepository.findAll();
    }


    public List<Plan> listarActivos() {

        return planRepository.findByActivoTrue();
    }


    public Plan buscarPorId(Long id) {

        return planRepository
                .findById(id)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "El plan solicitado no existe."
                        )
                );
    }


    public Plan guardar(Plan plan) {

        // NUEVO PLAN
        if (plan.getId() == null) {

            if (planRepository
                    .existsByNombreIgnoreCase(
                            plan.getNombre())) {

                throw new IllegalArgumentException(
                        "Ya existe un plan con ese nombre."
                );
            }
        }

        // EDICIÓN
        else {

            if (planRepository
                    .existsByNombreIgnoreCaseAndIdNot(
                            plan.getNombre(),
                            plan.getId())) {

                throw new IllegalArgumentException(
                        "Ya existe otro plan con ese nombre."
                );
            }
        }

        return planRepository.save(plan);
    }


    public void eliminar(Long id) {

        if (!planRepository.existsById(id)) {

            throw new IllegalArgumentException(
                    "El plan que intenta eliminar no existe."
            );
        }

        if (inscripcionRepository.existsByPlan_Id(id)) {

            throw new IllegalArgumentException(
                    "No se puede eliminar el plan porque tiene inscripciones registradas."
            );
        }

        planRepository.deleteById(id);
    }


    public long contar() {

        return planRepository.count();
    }
}