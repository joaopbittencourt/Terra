package com.house58.terra.common.service;

import com.house58.terra.common.security.CurrentUserService;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Preenche created_by / last_modified_by com o usuário do token (ou "Sistema" em rotinas internas). */
@Service
public class AuditingService implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        return CurrentUserService.currentAuditName().or(() -> Optional.of("Sistema"));
    }
}
