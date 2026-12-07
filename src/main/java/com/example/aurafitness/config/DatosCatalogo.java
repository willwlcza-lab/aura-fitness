package com.example.aurafitness.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatosCatalogo implements CommandLineRunner {
    private final JdbcTemplate db;
    public DatosCatalogo(JdbcTemplate db){this.db=db;}
    @Transactional public void run(String... args){
        if(db.queryForObject("select count(*) from horario",Integer.class)==0)
            for(int d=1;d<=7;d++)
                db.update("insert into horario values(?,?,?)",d,java.time.LocalTime.of(d<6?6:d==6?7:8,0),java.time.LocalTime.of(d<6?22:d==6?20:14,0));
        if(db.queryForObject("select count(*) from categoria",Integer.class)==0){
            db.update("insert into categoria(nombre) values('Entrenamiento')");
            db.update("insert into categoria(nombre,padre_id) select 'Fuerza',id from categoria where nombre='Entrenamiento'");
            db.update("insert into categoria(nombre,padre_id) select 'Pesas libres',id from categoria where nombre='Fuerza'");
        }
    }
}
