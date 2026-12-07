package com.example.aurafitness.config;

import com.example.aurafitness.model.Plan;
import com.example.aurafitness.repository.PlanRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner cargarPlanes(PlanRepository planRepository) {

        return args -> {

            if (planRepository.count() == 0) {

                planRepository.save(new Plan("Plan Básico", 70.00, "Ideal para quienes desean comenzar a entrenar.", "Acceso a sala de musculación", "Acceso a zona cardio", "Orientación básica"));


                planRepository.save(new Plan("Plan Plus", 100.00, "Una opción más completa para tu entrenamiento.", "Acceso completo al gimnasio", "Clases grupales", "Evaluación inicial"));


                planRepository.save(new Plan("Plan Premium", 140.00, "Mayor acompañamiento para alcanzar tus objetivos.", "Acceso completo al gimnasio", "Clases grupales", "Sesiones de orientación personalizada"));
            }
        };
    }
}