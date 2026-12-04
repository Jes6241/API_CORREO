package com.escom.correo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Informacion general que aparece en el encabezado de Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI correoOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("API de Envío de Correos - ESCOM")
                .version("1.0.0")
                .description("API REST con Spring Boot 4 para enviar correos electrónicos con archivo adjunto "
                        + "a través del servidor SMTP de Gmail, usando JavaMailSender y MimeMessageHelper.")
                .contact(new Contact().name("Jesús Reyes González")));
    }
}
