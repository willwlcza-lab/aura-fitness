package com.example.aurafitness.controller;

import java.time.LocalTime;
import com.example.aurafitness.service.Catalogo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/catalogo")
public class CatalogoController {
    private final Catalogo catalogo;
    private final JdbcTemplate db;
    public CatalogoController(Catalogo catalogo,JdbcTemplate db){this.catalogo=catalogo;this.db=db;}
    @GetMapping String panel(Model m){
        m.addAttribute("categorias",catalogo.arbol());m.addAttribute("horarios",catalogo.horarios());
        m.addAttribute("mensajes",db.queryForList("select * from consulta order by id desc"));return "catalogo";
    }
    @PostMapping("/categoria") String agregar(@RequestParam String nombre,@RequestParam(required=false) Long padre,RedirectAttributes r){
        try{catalogo.crear(nombre,padre);}catch(IllegalArgumentException e){r.addFlashAttribute("aviso",e.getMessage());}
        return "redirect:/admin/catalogo";
    }
    @PostMapping("/quitar") String quitar(@RequestParam long id,RedirectAttributes r){
        try{db.update("delete from categoria where id=?",id);}catch(DataIntegrityViolationException e){r.addFlashAttribute("aviso","Primero retira las subcategorías.");}
        return "redirect:/admin/catalogo";
    }
    @PostMapping("/horario") String horario(@RequestParam int dia,@RequestParam LocalTime apertura,@RequestParam LocalTime cierre,RedirectAttributes r){
        if(dia<1 || dia>7 || !apertura.isBefore(cierre)) r.addFlashAttribute("aviso","Elige un día válido y un cierre posterior a la apertura.");
        else db.update("update horario set apertura=?, cierre=? where dia=?",apertura,cierre,dia);
        return "redirect:/admin/catalogo";
    }
}
