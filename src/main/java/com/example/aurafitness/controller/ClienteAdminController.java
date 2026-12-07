package com.example.aurafitness.controller;

import com.example.aurafitness.model.Cliente;
import com.example.aurafitness.service.ClienteService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/clientes")
public class ClienteAdminController {

    private final ClienteService clienteService;


    public ClienteAdminController(ClienteService clienteService) {

        this.clienteService = clienteService;
    }


    // LISTAR
    @GetMapping
    public String listar(Model model) {

        model.addAttribute("clientes", clienteService.listarTodos());

        return "admin/clientes/lista";
    }


    // NUEVO
    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("cliente", new Cliente());

        return "admin/clientes/formulario";
    }


    // GUARDAR
    @PostMapping("/guardar")
    public String guardar(

            @Valid @ModelAttribute("cliente") Cliente cliente,

            BindingResult resultado,

            Model model,

            RedirectAttributes redirectAttributes) {


        if (resultado.hasErrors()) {

            return "admin/clientes/formulario";
        }


        boolean nuevo = cliente.getId() == null;


        try {

            clienteService.guardar(cliente);

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "admin/clientes/formulario";
        }


        redirectAttributes.addFlashAttribute("exito", nuevo ? "Cliente registrado correctamente." : "Cliente actualizado correctamente.");


        return "redirect:/admin/clientes";
    }


    // EDITAR
    @GetMapping("/editar/{id}")
    public String editar(

            @PathVariable Long id, Model model) {


        model.addAttribute("cliente", clienteService.buscarPorId(id));


        return "admin/clientes/formulario";
    }


    // ELIMINAR
    @PostMapping("/eliminar/{id}")
    public String eliminar(

            @PathVariable Long id,

            RedirectAttributes redirectAttributes) {


        try {

            clienteService.eliminar(id);


            redirectAttributes.addFlashAttribute("exito", "Cliente eliminado correctamente.");


        } catch (IllegalArgumentException e) {


            redirectAttributes.addFlashAttribute("error", e.getMessage());

        }


        return "redirect:/admin/clientes";
    }
}