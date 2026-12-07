package com.example.aurafitness.controller;

import com.example.aurafitness.model.Plan;
import com.example.aurafitness.service.PlanService;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/planes")
public class PlanAdminController {

    private final PlanService planService;

    public PlanAdminController(PlanService planService) {
        this.planService = planService;
    }


    // LISTAR
    @GetMapping
    public String listar(Model model) {

        model.addAttribute("planes", planService.listarTodos());

        return "admin/planes/lista";
    }


    // MOSTRAR FORMULARIO NUEVO
    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("plan", new Plan());

        return "admin/planes/formulario";
    }


    // GUARDAR
    @PostMapping("/guardar")
    public String guardar(

            @Valid @ModelAttribute("plan") Plan plan,

            BindingResult resultado,

            Model model,

            RedirectAttributes redirectAttributes) {


        if (resultado.hasErrors()) {

            return "admin/planes/formulario";
        }


        boolean nuevo = plan.getId() == null;


        try {

            planService.guardar(plan);

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "admin/planes/formulario";
        }


        redirectAttributes.addFlashAttribute("exito", nuevo ? "Plan registrado correctamente." : "Plan actualizado correctamente.");


        return "redirect:/admin/planes";
    }


    // EDITAR
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {

        model.addAttribute("plan", planService.buscarPorId(id));

        return "admin/planes/formulario";
    }


    // ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(

            @PathVariable Long id,

            RedirectAttributes redirectAttributes) {


        try {

            planService.eliminar(id);


            redirectAttributes.addFlashAttribute("exito", "Plan eliminado correctamente.");


        } catch (IllegalArgumentException e) {


            redirectAttributes.addFlashAttribute("error", e.getMessage());

        }


        return "redirect:/admin/planes";
    }
}