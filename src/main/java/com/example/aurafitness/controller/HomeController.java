package com.example.aurafitness.controller;

import com.example.aurafitness.model.ContactoForm;
import com.example.aurafitness.service.PlanService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController {
    private final PlanService planService;

    private final com.example.aurafitness.service.Catalogo catalogo;
    private final org.springframework.jdbc.core.JdbcTemplate db;
    public HomeController(PlanService planService, com.example.aurafitness.service.Catalogo catalogo, org.springframework.jdbc.core.JdbcTemplate db) {
        this.planService = planService; this.catalogo=catalogo; this.db=db;
    }

    // =========================
    // INICIO
    // =========================
    @GetMapping("/")
    public String inicio(Model model) {

        model.addAttribute("titulo", "AURA FITNESS");

        model.addAttribute("paginaActual", "inicio");

        return "index";
    }


    // =========================
    // NOSOTROS
    // =========================
    @GetMapping("/nosotros")
    public String nosotros(Model model) {

        model.addAttribute("titulo", "Nosotros | AURA FITNESS");

        model.addAttribute("paginaActual", "nosotros");

        return "nosotros";
    }


    // =========================
    // SERVICIOS
    // =========================
    @GetMapping("/servicios")
    public String servicios(Model model) {

        model.addAttribute("titulo", "Servicios | AURA FITNESS");

        model.addAttribute("paginaActual", "servicios");

        model.addAttribute("categorias",catalogo.arbol());
        return "servicios";
    }


    // =========================
    // PLANES
    // =========================
    @GetMapping("/planes")
    public String planes(Model model) {

        model.addAttribute("titulo", "Planes | AURA FITNESS");

        model.addAttribute("paginaActual", "planes");

        model.addAttribute("planes", planService.listarActivos());

        return "planes";
    }


    // =========================
    // ENTRENADORES
    // =========================
    @GetMapping("/entrenadores")
    public String entrenadores(Model model) {

        model.addAttribute("titulo", "Entrenadores | AURA FITNESS");

        model.addAttribute("paginaActual", "entrenadores");

        return "entrenadores";
    }


    // =========================
    // HORARIOS
    // =========================
    @GetMapping("/horarios")
    public String horarios(Model model) {

        model.addAttribute("titulo", "Horarios | AURA FITNESS");

        model.addAttribute("paginaActual", "horarios");

        model.addAttribute("horarios",catalogo.horarios());
        return "horarios";
    }


    // =========================
    // CONTACTO - MOSTRAR FORMULARIO
    // =========================
    @GetMapping("/contacto")
    public String contacto(Model model) {

        model.addAttribute("titulo", "Contacto | AURA FITNESS");

        model.addAttribute("paginaActual", "contacto");

        model.addAttribute("contactoForm", new ContactoForm());

        return "contacto";
    }


    // =========================
    // CONTACTO - PROCESAR FORMULARIO
    // =========================
    @PostMapping("/contacto")
    public String procesarContacto(

            @Valid @ModelAttribute("contactoForm") ContactoForm contactoForm,

            BindingResult resultado,

            Model model) {

        model.addAttribute("titulo", "Contacto | AURA FITNESS");

        model.addAttribute("paginaActual", "contacto");

        if (resultado.hasErrors()) {
            return "contacto";
        }

        db.update("insert into consulta(nombre,correo,mensaje) values(?,?,?)", contactoForm.getNombre(), contactoForm.getCorreo(), contactoForm.getMensaje());
        model.addAttribute("mensajeExito", "Tu mensaje fue registrado correctamente. " + "AURA FITNESS se pondrá en contacto contigo.");

        model.addAttribute("contactoForm", new ContactoForm());

        return "contacto";
    }

}