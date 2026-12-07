package com.example.aurafitness.service;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Catalogo {
    private final JdbcTemplate db;
    public Catalogo(JdbcTemplate db){this.db=db;}
    public record Categoria(long id,String nombre,Long padre){}
    public record Fila(long id,String ruta){}
    public List<Fila> arbol(){
        var filas=db.query("select id,nombre,padre_id from categoria order by nombre,id",
            (r,i)-> new Categoria(r.getLong(1),r.getString(2),r.getObject(3,Long.class)));
        Map<Long,List<Categoria>> hijos=new HashMap<>();
        for(var c:filas) hijos.computeIfAbsent(c.padre(),k->new ArrayList<>()).add(c);
        List<Fila> salida=new ArrayList<>();
        recorrer(null,"",0,hijos,new HashSet<>(),salida);
        return salida;
    }
    private void recorrer(Long padre,String prefijo,int nivel,Map<Long,List<Categoria>> hijos,Set<Long> vistos,List<Fila> salida){
        if(nivel>=32) return;
        for(var c:hijos.getOrDefault(padre,List.of())){
            if(!vistos.add(c.id())) continue;
            String ruta=prefijo+c.nombre();
            salida.add(new Fila(c.id(),ruta));
            recorrer(c.id(),ruta+" › ",nivel+1,hijos,vistos,salida);
        }
    }
    @Transactional
    public void crear(String nombre,Long padre){
        if(nombre.isBlank() || nombre.length()>80) throw new IllegalArgumentException("Escribe un nombre de hasta 80 caracteres.");
        Long actual=padre;
        for(int n=1;actual!=null;n++){
            if(n>=32) throw new IllegalArgumentException("Se alcanzó la profundidad máxima.");
            var padres=db.query("select padre_id from categoria where id=?", (r,i)->r.getObject(1,Long.class),actual);
            if(padres.isEmpty()) throw new IllegalArgumentException("Selecciona una categoría existente.");
            actual=padres.get(0);
        }
        db.update("insert into categoria(nombre,padre_id) values(?,?)",nombre.trim(),padre);
    }
    public List<Map<String,Object>> horarios(){return db.queryForList("select * from horario order by dia");}
}
