package com.example.aurafitness.controller;

import com.example.aurafitness.model.Plan;
import com.example.aurafitness.service.PlanService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/planes")
public class PlanRestController {

    private final PlanService planService;

    public PlanRestController(PlanService planService) {
        this.planService = planService;
    }


    // GET - LISTAR
    @GetMapping
    public List<Plan> listar() {

        return planService.listarTodos();
    }


    // GET - BUSCAR POR ID
    @GetMapping("/{id}")
    public ResponseEntity<?> obtener(@PathVariable Long id) {

        try {

            return ResponseEntity.ok(planService.buscarPorId(id));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }


    // POST - CREAR
    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Plan plan) {

        try {

            plan.setId(null);

            Plan guardado = planService.guardar(plan);

            return ResponseEntity.status(HttpStatus.CREATED).body(guardado);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    // PUT - ACTUALIZAR
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable Long id, @Valid @RequestBody Plan plan) {

        try {

            planService.buscarPorId(id);

            plan.setId(id);

            return ResponseEntity.ok(planService.guardar(plan));

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    // DELETE - ELIMINAR
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {

        try {

            planService.eliminar(id);

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}