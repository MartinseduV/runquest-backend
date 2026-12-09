package com.runquest.runquest_backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openApi () {
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        Components components = new Components()
                .addSecuritySchemes("bearerAuth",securityScheme);

        Info info = new Info()
            .title("RunQuest API")
                .version("1.0.0")
                .description("REST API for a gamified running application, featuring player progression ," +
                        "run tracking and JWT authentication");


        return new OpenAPI()
                .components(components)
                .info(info);
    }

}