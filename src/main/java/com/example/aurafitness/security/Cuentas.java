package com.example.aurafitness.security;

import java.time.Instant;
import java.util.*;
import java.security.*;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import java.math.BigDecimal;

@Controller
public class Cuentas implements CommandLineRunner {
    private final JdbcTemplate db;
    private final BCryptPasswordEncoder encoder;
    private final SecretKey llave;
    private final Environment env;
    private final Perfiles perfiles;
    public Cuentas(JdbcTemplate db, BCryptPasswordEncoder encoder, SecretKey llave, Environment env, Perfiles perfiles) {
        this.db=db; this.encoder=encoder; this.llave=llave; this.env=env; this.perfiles=perfiles;
    }
    public void run(String... args) {
        String correo=env.getProperty("ADMIN_EMAIL"), clave=env.getProperty("ADMIN_PASSWORD");
        if(correo==null || clave==null) return;
        if(!valido(correo,clave)) throw new IllegalArgumentException("Revisa los datos de alta del administrador");
        if(db.queryForObject("select count(*) from cuenta where correo=?",Integer.class,correo)==0)
            db.update("insert into cuenta(correo,clave,rol) values(?,?,'ADMIN')",correo,encoder.encode(clave));
    }
    private boolean valido(String correo,String clave) {
        return correo.length()<=150 && correo.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") && clave.length()>=12 && clave.getBytes(StandardCharsets.UTF_8).length<=72;
    }
    private String hash(String codigo) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(codigo.getBytes(StandardCharsets.UTF_8)));
    }
    @GetMapping("/login") String login(){return "login";}
    @GetMapping("/registro") String registro(){return "registro";}
    @PostMapping("/registro") String alta(@RequestParam String correo,@RequestParam String clave,
            @Valid @ModelAttribute PerfilForm perfil, BindingResult errores, Model m) throws Exception {
        correo=correo.trim();
        if(!valido(correo,clave) || correo.length()>100 || errores.hasErrors()){
            m.addAttribute("aviso","Revisa los datos personales y la contraseña.");return "registro";
        }
        String codigo=UUID.randomUUID().toString();
        try {
            perfiles.registrar(correo,encoder.encode(clave),hash(codigo),perfil);
        } catch(org.springframework.dao.DataIntegrityViolationException ex){
            m.addAttribute("aviso","El DNI o correo ya tiene una ficha. Consulta con administración si ya eres socio.");return "registro";
        }
        m.addAttribute("codigo",codigo);m.addAttribute("correoCreado",correo);return "registro";
    }
    @PostMapping("/recuperar") String recuperar(@RequestParam String correo,@RequestParam String clave,@RequestParam String codigo,Model m) throws Exception {
        if (valido(correo,clave)){
            String nuevo=UUID.randomUUID().toString();
            if(db.update("update cuenta set clave=?,recuperacion=? where correo=? and recuperacion=?",encoder.encode(clave),hash(nuevo),correo,hash(codigo))==1){
                m.addAttribute("codigo",nuevo);return "registro";
            }
        }
        m.addAttribute("aviso","Verifica los datos de recuperación.");return "registro";
    }
    @GetMapping("/cuenta") String cuenta(Authentication a,Model m){
        cargarPerfil(a.getName(),m);
        return "cuenta";
    }
    @PostMapping("/cuenta/perfil") String guardarPerfil(Authentication a,@Valid @ModelAttribute PerfilForm perfil,
            BindingResult resultado,Model m){
        if(a.getAuthorities().stream().anyMatch(r->r.getAuthority().equals("ROLE_ADMIN"))) return "redirect:/admin";
        if(resultado.hasErrors()){
            cargarPerfil(a.getName(),m);m.addAttribute("aviso","Revisa los datos personales ingresados.");return "cuenta";
        }
        try {
            perfiles.guardar(a.getName(),perfil);
            m.addAttribute("exito","Tu información personal se actualizó.");
        } catch(org.springframework.dao.DataIntegrityViolationException ex){
            m.addAttribute("aviso","El DNI o correo ya figura en otra ficha. Solicita la vinculación en administración.");
        }
        cargarPerfil(a.getName(),m);return "cuenta";
    }
    private void cargarPerfil(String correo,Model m){
        var cuenta=db.queryForMap("""
            select c.correo,c.rol,cl.nombres,cl.apellidos,cl.dni,cl.telefono,c.genero,c.edad,c.peso,c.cliente_id
            from cuenta c left join clientes cl on cl.id=c.cliente_id where c.correo=?
            """,correo);
        m.addAttribute("perfil",cuenta);
        if(!m.containsAttribute("perfilForm")){
            PerfilForm f=new PerfilForm();
            f.setNombres((String)cuenta.get("nombres"));f.setApellidos((String)cuenta.get("apellidos"));
            f.setDni((String)cuenta.get("dni"));f.setTelefono((String)cuenta.get("telefono"));
            f.setGenero((String)cuenta.get("genero"));f.setEdad((Integer)cuenta.get("edad"));
            f.setPeso((BigDecimal)cuenta.get("peso"));m.addAttribute("perfilForm",f);
        }
        var membresias=db.queryForList("""
            select p.nombre as plan,p.precio,i.fecha_inscripcion,i.fecha_inscripcion + coalesce(i.dias_contratados,p.duracion_dias) as vencimiento,
            case when i.estado<>'ACTIVA' then 'Inactiva' when current_date<i.fecha_inscripcion then 'Programada'
            when current_date >= i.fecha_inscripcion + coalesce(i.dias_contratados,p.duracion_dias) then 'Vencida' else 'Vigente' end as estado
            from inscripciones i join planes p on p.id=i.plan_id where i.cliente_id=?
            order by case when i.estado='ACTIVA' then 0 else 1 end,i.fecha_inscripcion desc,i.id desc limit 1
            """,cuenta.get("cliente_id"));
        m.addAttribute("membresia",membresias.isEmpty()?null:membresias.get(0));
    }
    @ResponseBody @PostMapping("/cuenta/token") Map<String,String> token(Authentication a) throws Exception {
        Instant ahora=Instant.now();
        var claims=new JWTClaimsSet.Builder().issuer("aura-fitness").subject(a.getName())
            .issueTime(Date.from(ahora)).expirationTime(Date.from(ahora.plusSeconds(300)))
            .claim("roles",a.getAuthorities().stream().map(r->r.getAuthority().substring(5)).toList()).build();
        var jwt=new SignedJWT(new JWSHeader(JWSAlgorithm.HS256),claims);
        jwt.sign(new MACSigner(llave.getEncoded()));return Map.of("token",jwt.serialize());
    }
    @ResponseBody @GetMapping("/api/yo") Map<String,String> yo(Authentication a){return Map.of("correo",a.getName());}
}
