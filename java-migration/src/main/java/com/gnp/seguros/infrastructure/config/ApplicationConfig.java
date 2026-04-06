package com.gnp.seguros.infrastructure.config;

import com.gnp.seguros.application.port.out.PolizaRepository;
import com.gnp.seguros.application.service.PolizaService;
import com.gnp.seguros.domain.service.CalculadoraPrimaService;
import com.gnp.seguros.domain.service.ValidadorPolizaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de Spring para la aplicación
 * Aquí se conectan todas las capas de la arquitectura hexagonal
 */
@Configuration
public class ApplicationConfig {
    
    /**
     * Bean del servicio de cálculo de primas (Dominio Puro)
     */
    @Bean
    public CalculadoraPrimaService calculadoraPrimaService() {
        return new CalculadoraPrimaService();
    }
    
    /**
     * Bean del servicio de validación (Dominio Puro)
     */
    @Bean
    public ValidadorPolizaService validadorPolizaService() {
        return new ValidadorPolizaService();
    }
    
    /**
     * Bean del servicio de aplicación (Casos de Uso)
     * Conecta el dominio con la infraestructura
     */
    @Bean
    public PolizaService polizaService(
            PolizaRepository polizaRepository,
            ValidadorPolizaService validadorPolizaService,
            CalculadoraPrimaService calculadoraPrimaService) {
        
        return new PolizaService(
                polizaRepository,
                validadorPolizaService,
                calculadoraPrimaService
        );
    }
}

// Made with Bob
