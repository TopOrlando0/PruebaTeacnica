package com.chakray.prueba.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
     OpenAPI springShopOpenAPI() {
        return new OpenAPI()
                .info(new Info().title("API de Direcciones y Usuarios")
                .description("API REST para gestión de Usuarios y Direcciones")
                .version("v1.0"))
                .externalDocs(new ExternalDocumentation()
                .description("Repositorio del proyecto")
                .url("https://github.com/tu_usuario/tu_proyecto"));
    }
}
