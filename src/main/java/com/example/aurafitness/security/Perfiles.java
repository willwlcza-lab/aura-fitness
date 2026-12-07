package com.example.aurafitness.security;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Perfiles {
    private final JdbcTemplate db;
    private final com.example.aurafitness.repository.ClienteRepository clientes;
    public Perfiles(JdbcTemplate db,com.example.aurafitness.repository.ClienteRepository clientes){
        this.db=db;this.clientes=clientes;
    }

    @Transactional
    public void registrar(String correo,String clave,String recuperacion,PerfilForm perfil){
        db.update("insert into cuenta(correo,clave,rol,recuperacion) values(?,?,'CLIENTE',?)",correo,clave,recuperacion);
        // Una ficha inscrita en recepción requiere validación del administrador.
        if(Boolean.TRUE.equals(db.queryForObject("select exists(select 1 from clientes where lower(correo)=lower(?) and dni=?)",
                Boolean.class,correo,perfil.getDni()))){
            db.update("update cuenta set genero=?,edad=?,peso=? where correo=?",perfil.getGenero(),perfil.getEdad(),perfil.getPeso(),correo);
            return;
        }
        guardar(correo,perfil);
    }

    @Transactional
    public void guardar(String correo,PerfilForm perfil){
        Long id=db.queryForObject("select cliente_id from cuenta where correo=? and rol='CLIENTE' for update",Long.class,correo);
        if(id==null){
            var nuevo=new com.example.aurafitness.model.Cliente(perfil.getNombres().trim(),perfil.getApellidos().trim(),perfil.getDni(),correo,perfil.getTelefono());
            id=clientes.saveAndFlush(nuevo).getId();
        }else{
            db.update("update clientes set nombres=?,apellidos=?,dni=?,telefono=? where id=?",
                perfil.getNombres().trim(),perfil.getApellidos().trim(),perfil.getDni(),perfil.getTelefono(),id);
        }
        db.update("update cuenta set cliente_id=?,genero=?,edad=?,peso=? where correo=?",
            id,perfil.getGenero(),perfil.getEdad(),perfil.getPeso(),correo);
    }
}
