package com.house58.terra.common.security;

import com.house58.terra.schedule.dao.SheduleRepository;
import com.house58.terra.user.dao.TherapistRepository;
import com.house58.terra.user.entity.Therapist;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Ponto único para descobrir quem é o usuário autenticado e se ele pode acessar
 * dados de um paciente/contrato.
 *
 * Regras:
 *  - ADMIN, ADMINASSISTANT e RECEPCIONIST acessam todos os pacientes.
 *  - TERAPIST só acessa pacientes/contratos em que tem agendamento (SShedule).
 *
 * A identificação do terapeuta é feita por igualdade exata: primeiro pelo "sub"
 * do token (keycloakId), depois pelo e-mail do token. Nunca por LIKE.
 */
@Service
public class CurrentUserService {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_ADMINASSISTANT = "ROLE_ADMINASSISTANT";
    public static final String ROLE_RECEPCIONIST = "ROLE_RECEPCIONIST";
    public static final String ROLE_TERAPIST = "ROLE_TERAPIST";

    private static final Set<String> FULL_PATIENT_ACCESS = Set.of(ROLE_ADMIN, ROLE_ADMINASSISTANT, ROLE_RECEPCIONIST);

    private final TherapistRepository therapistRepository;
    private final SheduleRepository sheduleRepository;

    public CurrentUserService(TherapistRepository therapistRepository, SheduleRepository sheduleRepository) {
        this.therapistRepository = therapistRepository;
        this.sheduleRepository = sheduleRepository;
    }

    public Authentication authentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario não autenticado");
        }
        return authentication;
    }

    public Jwt jwt() {
        if (authentication().getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
    }

    /** Identificador estável do usuário no Keycloak (claim "sub"). */
    public String subject() {
        return jwt().getSubject();
    }

    /** Nome legível para trilhas de auditoria: preferred_username, ou o sub se não houver. */
    public String auditName() {
        return currentAuditName().orElseThrow(() ->
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario não autenticado"));
    }

    /**
     * Versão estática para quem não recebe este serviço por injeção (ex.: AuditorAware).
     * Vazio quando não há usuário autenticado com JWT.
     */
    public static Optional<String> currentAuditName() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            return Optional.empty();
        }
        String username = jwt.getClaimAsString("preferred_username");
        return Optional.of(username != null ? username : jwt.getSubject());
    }

    public String email() {
        Jwt jwt = jwt();
        String email = jwt.getClaimAsString("email");
        return email != null ? email : jwt.getClaimAsString("preferred_username");
    }

    public Set<String> authorities() {
        return authentication().getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    public boolean hasRole(String role) {
        return authorities().contains(role);
    }

    public boolean isAdmin() {
        return hasRole(ROLE_ADMIN);
    }

    public boolean hasFullPatientAccess() {
        return authorities().stream().anyMatch(FULL_PATIENT_ACCESS::contains);
    }

    /** Terapeuta correspondente ao token, se existir. */
    public Optional<Therapist> currentTherapist() {
        Therapist therapist = therapistRepository.findByKeycloakId(subject());
        if (therapist == null && email() != null) {
            therapist = therapistRepository.findTeamByEmail(email());
        }
        return Optional.ofNullable(therapist);
    }

    public Therapist requireCurrentTherapist() {
        return currentTherapist().orElseThrow(() ->
                new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário não está cadastrado como terapeuta"));
    }

    public void checkContractAccess(UUID contractId) {
        if (hasFullPatientAccess()) return;
        Therapist therapist = requireCurrentTherapist();
        if (!sheduleRepository.existsByContractAndTherapist(contractId, therapist.getId())) {
            throw forbidden();
        }
    }

    public void checkPatientAccess(UUID patientId) {
        if (hasFullPatientAccess()) return;
        Therapist therapist = requireCurrentTherapist();
        if (!sheduleRepository.existsByPatientAndTherapist(patientId, therapist.getId())) {
            throw forbidden();
        }
    }

    public void checkScheduleAccess(UUID scheduleId) {
        if (hasFullPatientAccess()) return;
        UUID contractId = sheduleRepository.findById(scheduleId)
                .map(s -> s.getContract() != null ? s.getContract().getId() : null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));
        if (contractId == null) throw forbidden();
        checkContractAccess(contractId);
    }

    public void checkTherapistAccess(UUID therapistId) {
        if (hasFullPatientAccess()) return;
        if (!requireCurrentTherapist().getId().equals(therapistId)) {
            throw forbidden();
        }
    }

    private ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado a este recurso");
    }
}
