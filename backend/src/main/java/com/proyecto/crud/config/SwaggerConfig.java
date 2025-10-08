package com.proyecto.crud.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CRUD API")
                        .version("1.0.0")
                        .description("API REST para operaciones CRUD con Spring Boot y PostgreSQL")
                        .contact(new Contact()
                                .name("Proyecto CRUD")
                                .email("contact@proyecto.com")));
    }
}
