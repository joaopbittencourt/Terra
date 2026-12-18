package com.house58.terra.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Separado da classe principal para não exigir JPA em testes de fatia (@WebMvcTest). */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditingService")
public class JpaAuditingConfig {
}
