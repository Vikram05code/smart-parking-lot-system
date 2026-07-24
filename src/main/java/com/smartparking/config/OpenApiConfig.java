package com.smartparking.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name:Smart Parking System}")
    private String appName;

    @Bean
    public OpenAPI smartParkingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Parking Lot System API")
                        .version("1.0.0")
                        .description("""
                                Production-grade Smart Parking Lot Management System.
                                
                                **Features:**
                                - Automatic spot allocation by vehicle type (MOTORCYCLE → SMALL, CAR → MEDIUM, BUS → LARGE)
                                - Real-time availability tracking
                                - Concurrent-safe spot assignment via pessimistic DB locking
                                - Fee calculation: Motorcycle ₹20/hr · Car ₹40/hr · Bus ₹80/hr (minimum 1 hour, partial hours rounded up)
                                
                                **Typical Flow:** `POST /api/v1/parking/entry` → park → `POST /api/v1/parking/exit`
                                """)
                        .contact(new Contact()
                                .name("Smart Parking Team")
                                .email("support@smartparking.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("/").description("Current environment")))
                .tags(List.of(
                        new Tag().name("Parking Operations").description("Vehicle entry, exit and fee management"),
                        new Tag().name("Parking Spots").description("Real-time spot availability and management"),
                        new Tag().name("Tickets").description("Parking ticket history and details"),
                        new Tag().name("System").description("Health and system information")));
    }
}
