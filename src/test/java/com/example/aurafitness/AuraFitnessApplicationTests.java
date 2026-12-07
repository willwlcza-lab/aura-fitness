package com.example.aurafitness;

import java.util.*;
import java.util.regex.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.web.csrf.CsrfToken;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuraFitnessApplicationTests {
    @Autowired MockMvc mvc;
    static final String clave=UUID.randomUUID().toString();
    @DynamicPropertySource static void demo(DynamicPropertyRegistry props){
        props.add("JWT_SECRET",()->Base64.getEncoder().encodeToString(clave.getBytes()));
        props.add("ADMIN_EMAIL",()->"admin@example.test");
        props.add("ADMIN_PASSWORD",()->clave);
    }
    @Test void recorrido() throws Exception {
        for(String url: List.of("/","/nosotros","/servicios","/planes","/entrenadores","/horarios","/login","/registro"))
            mvc.perform(get(url)).andExpect(status().isOk());
        mvc.perform(get("/contacto")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/api/planes")).andExpect(status().isUnauthorized());
        MockHttpSession sesion=new MockHttpSession();
        var page=mvc.perform(get("/registro").session(sesion)).andReturn();
        String csrf=((CsrfToken)page.getRequest().getAttribute("_csrf")).getToken();
        mvc.perform(post("/registro").session(sesion).param("_csrf",csrf).param("correo","socio@example.test").param("clave",clave).param("nombres","Socio").param("apellidos","Demo").param("dni","12345678").param("telefono","900000000").param("edad","25").param("peso","60").param("genero","No especificar"))
            .andExpect(model().attributeExists("codigo"));
        mvc.perform(post("/login").session(sesion).param("_csrf",csrf).param("username","socio@example.test").param("password",clave))
            .andExpect(redirectedUrl("/cuenta"));
        mvc.perform(get("/admin").session(sesion)).andExpect(status().isForbidden());
        var cuenta=mvc.perform(get("/cuenta").session(sesion)).andExpect(status().isOk()).andReturn();
        csrf=((CsrfToken)cuenta.getRequest().getAttribute("_csrf")).getToken();
        var emision=mvc.perform(post("/cuenta/token").session(sesion).param("_csrf",csrf)).andExpect(status().isOk()).andReturn();
        String token=emision.getResponse().getContentAsString().split("\"")[3];
        mvc.perform(get("/api/yo").header("Authorization","Bearer "+token)).andExpect(status().isOk());
        mvc.perform(get("/api/planes").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
        mvc.perform(post("/contacto").session(sesion).param("_csrf",csrf).param("correo","socio@example.test")
            .param("nombre","Socio Demo").param("mensaje","Solicito información del plan Plus")).andExpect(model().attributeExists("mensajeExito"));
        mvc.perform(post("/logout").session(sesion).param("_csrf",csrf)).andExpect(status().is3xxRedirection());
        sesion=new MockHttpSession();
        var login=mvc.perform(get("/login").session(sesion)).andReturn();
        csrf=((CsrfToken)login.getRequest().getAttribute("_csrf")).getToken();
        mvc.perform(post("/login").session(sesion).param("_csrf",csrf).param("username","admin@example.test").param("password",clave)).andExpect(redirectedUrl("/cuenta"));
        for(String url:List.of("/admin","/admin/cuentas","/admin/planes","/admin/clientes","/admin/inscripciones","/admin/catalogo"))
            mvc.perform(get(url).session(sesion)).andExpect(status().isOk());
        var panel=mvc.perform(get("/admin/catalogo").session(sesion)).andReturn();
        assertTrue(panel.getResponse().getContentAsString().contains("Socio Demo"));
        csrf=((CsrfToken)panel.getRequest().getAttribute("_csrf")).getToken();
        mvc.perform(post("/admin/catalogo/categoria").session(sesion).param("_csrf",csrf).param("nombre","Pilates").param("padre","1")).andExpect(status().is3xxRedirection());
        assertTrue(mvc.perform(get("/servicios")).andReturn().getResponse().getContentAsString().contains("Pilates"));
        mvc.perform(post("/admin/catalogo/horario").session(sesion).param("_csrf",csrf).param("dia","1").param("apertura","07:15").param("cierre","21:30")).andExpect(status().is3xxRedirection());
        assertTrue(mvc.perform(get("/horarios")).andReturn().getResponse().getContentAsString().contains("07:15"));
    }
}
