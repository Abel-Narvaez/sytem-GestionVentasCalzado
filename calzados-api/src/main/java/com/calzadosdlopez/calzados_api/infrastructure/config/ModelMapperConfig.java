package com.calzadosdlopez.calzados_api.infrastructure.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        // CORRECCIÓN: la estrategia por defecto (STANDARD) puede mapear campos de más
        // de forma silenciosa (p. ej. idProducto desde un DTO de request sobrescribiendo
        // el ID de la entidad). STRICT solo mapea cuando el nombre y tipo coinciden
        // exactamente, eliminando mapeos ambiguos no deseados.
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        return modelMapper;
    }
}