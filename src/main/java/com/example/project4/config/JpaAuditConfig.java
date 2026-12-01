package com.example.project4.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditConfig
{
    @Bean
    public AuditorAware<String> auditorProvider()
    {
        // Without Spring Security, return a fixed name.
        // With Spring Security, read the logged-in user from SecurityContextHolder.
        return () -> Optional.of("system");
    }
}