package com.example.aurafitness.controller;

import com.example.aurafitness.service.ClienteService;
import com.example.aurafitness.service.InscripcionService;
import com.example.aurafitness.service.PlanService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    private final PlanService planService;
    private final ClienteService clienteService;
    private final InscripcionService inscripcionService;


    public AdminController(PlanService planService, ClienteService clienteService, InscripcionService inscripcionService) {

        this.planService = planService;
        this.clienteService = clienteService;
        this.inscripcionService = inscripcionService;
    }


    @GetMapping("/admin")
    public String panel(Model model) {

        model.addAttribute("totalPlanes", planService.contar());

        model.addAttribute("totalClientes", clienteService.contar());

        model.addAttribute("totalInscripciones", inscripcionService.contar());

        return "admin/dashboard";
    }
}