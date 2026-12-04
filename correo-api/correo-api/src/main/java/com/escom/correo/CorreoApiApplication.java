package com.escom.correo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicacion. Levanta el servidor embebido y la
 * autoconfiguracion de JavaMailSender y Swagger UI.
 */
@SpringBootApplication
public class CorreoApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CorreoApiApplication.class, args);
    }
}
