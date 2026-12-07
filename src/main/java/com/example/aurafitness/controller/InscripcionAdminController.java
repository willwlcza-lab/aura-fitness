package com.example.aurafitness.controller;

import com.example.aurafitness.dto.InscripcionForm;
import com.example.aurafitness.model.EstadoInscripcion;
import com.example.aurafitness.service.ClienteService;
import com.example.aurafitness.service.InscripcionService;
import com.example.aurafitness.service.PlanService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/inscripciones")
public class InscripcionAdminController {

    private final InscripcionService inscripcionService;

    private final ClienteService clienteService;

    private final PlanService planService;


    public InscripcionAdminController(InscripcionService inscripcionService, ClienteService clienteService, PlanService planService) {

        this.inscripcionService = inscripcionService;

        this.clienteService = clienteService;

        this.planService = planService;
    }


    // LISTAR
    @GetMapping
    public String listar(Model model) {

        model.addAttribute("inscripciones", inscripcionService.listarTodos());

        return "admin/inscripciones/lista";
    }


    // NUEVA
    @GetMapping("/nueva")
    public String nueva(Model model) {

        model.addAttribute("inscripcionForm", new InscripcionForm());

        cargarCombos(model);

        return "admin/inscripciones/formulario";
    }


    // GUARDAR
    @PostMapping("/guardar")
    public String guardar(

            @Valid @ModelAttribute("inscripcionForm") InscripcionForm form,

            BindingResult resultado,

            Model model,

            RedirectAttributes redirectAttributes) {


        if (resultado.hasErrors()) {

            cargarCombos(model);

            return "admin/inscripciones/formulario";
        }


        boolean nueva = form.getId() == null;


        try {

            inscripcionService.guardar(form);

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            cargarCombos(model);

            return "admin/inscripciones/formulario";
        }


        redirectAttributes.addFlashAttribute("exito", nueva ? "Inscripción registrada correctamente." : "Inscripción actualizada correctamente.");


        return "redirect:/admin/inscripciones";
    }


    // EDITAR
    @GetMapping("/editar/{id}")
    public String editar(

            @PathVariable Long id, Model model) {


        model.addAttribute("inscripcionForm", inscripcionService.obtenerFormulario(id));


        cargarCombos(model);


        return "admin/inscripciones/formulario";
    }


    // ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(

            @PathVariable Long id,

            RedirectAttributes redirectAttributes) {


        try {

            inscripcionService.eliminar(id);


            redirectAttributes.addFlashAttribute("exito", "Inscripción eliminada correctamente.");


        } catch (IllegalArgumentException e) {


            redirectAttributes.addFlashAttribute("error", e.getMessage());

        }


        return "redirect:/admin/inscripciones";
    }


    private void cargarCombos(Model model) {


        model.addAttribute("clientes", clienteService.listarActivos());


        model.addAttribute("planes", planService.listarActivos());


        model.addAttribute("estados", EstadoInscripcion.values());
    }
}