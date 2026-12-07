package com.example.aurafitness.config;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations=Controller.class)
public class MenuModel {
 @ModelAttribute("enAcceso") public boolean acceso(jakarta.servlet.http.HttpServletRequest req){return req.getServletPath().equals("/login") || req.getRequestURI().endsWith("/login");}
 @ModelAttribute("sesionActiva") public boolean activa(Authentication a){return a!=null && a.isAuthenticated() && !"anonymousUser".equals(a.getPrincipal());}
 @ModelAttribute("esAdmin") public boolean administrador(Authentication a){return a!=null && a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN"));}
}
