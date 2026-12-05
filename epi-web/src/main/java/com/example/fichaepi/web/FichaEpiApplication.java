package com.example.fichaepi.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação Web Spring Boot ({@code epi-web}),
 * que consome a biblioteca {@code epi-core} para regras de negócio e persistência JDBC.
 */
@SpringBootApplication
public class FichaEpiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FichaEpiApplication.class, args);
    }
}
