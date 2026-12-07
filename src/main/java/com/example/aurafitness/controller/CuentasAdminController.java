package com.example.aurafitness.controller;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/cuentas")
public class CuentasAdminController {
    private final JdbcTemplate db;
    public CuentasAdminController(JdbcTemplate db){this.db=db;}
    @GetMapping public String listar(Model m){
        m.addAttribute("cuentas",db.queryForList("""
            select c.correo,c.rol,cl.nombres,cl.apellidos,c.cliente_id,c.genero,c.edad,c.peso,c.suspendida,
            cl.telefono,cl.dni,p.nombre as plan,
            i.fecha_inscripcion,
            case when i.fecha_inscripcion is not null then i.fecha_inscripcion + coalesce(i.dias_contratados,p.duracion_dias) end as vence
            from cuenta c
            left join clientes cl on cl.id=c.cliente_id
            left join inscripciones i on i.id=(select x.id from inscripciones x where x.cliente_id=cl.id
                and x.estado='ACTIVA' order by x.fecha_inscripcion desc,x.id desc limit 1)
            left join planes p on p.id=i.plan_id order by c.rol,c.correo
            """));return "admin/cuentas";
    }
    @PostMapping("/{correo}/suspender") public String suspender(@PathVariable String correo,RedirectAttributes r){
        int n=db.update("update cuenta set suspendida=true where correo=? and rol='CLIENTE'",correo);
        r.addFlashAttribute(n==1?"exito":"error",n==1?"Cuenta suspendida.":"No se encontró una cuenta de cliente.");return "redirect:/admin/cuentas";
    }
    @PostMapping("/{correo}/activar") public String activar(@PathVariable String correo,RedirectAttributes r){
        int n=db.update("update cuenta set suspendida=false where correo=? and rol='CLIENTE'",correo);
        r.addFlashAttribute(n==1?"exito":"error",n==1?"Cuenta activada.":"No se encontró una cuenta de cliente.");return "redirect:/admin/cuentas";
    }
    @PostMapping("/{correo}/vincular") public String vincular(@PathVariable String correo,@RequestParam String dni,RedirectAttributes r){
        int n=db.update("""
            update cuenta set cliente_id=(select id from clientes where dni=?)
            where correo=? and rol='CLIENTE' and cliente_id is null
            and exists(select 1 from clientes cl where cl.dni=? and lower(cl.correo)=lower(cuenta.correo)
                and not exists(select 1 from cuenta otra where otra.cliente_id=cl.id))
            """,dni,correo,dni);
        r.addFlashAttribute(n==1?"exito":"error",n==1?"Ficha vinculada.":"Verifica la identidad, el DNI y el correo de la ficha existente.");
        return "redirect:/admin/cuentas";
    }
}
