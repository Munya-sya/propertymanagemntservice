package com.property.management;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main Spring Boot Application
 *
 * Security Features:
 * - JWT-based authentication and authorization
 * - BCrypt password encryption
 * - AES-256 encryption for sensitive property data at rest
 * - HTTPS/TLS for data in transit
 * - Jasypt for encrypting application properties
 * - PostgreSQL with SSL connection
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableEncryptableProperties
public class PropertyManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(PropertyManagementApplication.class, args);
    }
}
