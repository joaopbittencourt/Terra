package com.house58.terra.common.component;

import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuditorAwareImpl implements AuditorAware<String> {
    @Override
    public Optional<String> getCurrentAuditor() {
        // Exemplo simples. Se usar Spring Security, pegue do SecurityContextHolder
        return Optional.of("Sistema");
    }
}
