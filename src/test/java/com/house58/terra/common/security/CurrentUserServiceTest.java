package com.house58.terra.common.security;

import com.house58.terra.schedule.dao.SheduleRepository;
import com.house58.terra.user.dao.TherapistRepository;
import com.house58.terra.user.entity.Therapist;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CurrentUserServiceTest {

    private TherapistRepository therapistRepository;
    private SheduleRepository sheduleRepository;
    private CurrentUserService service;
    private final UUID therapistId = UUID.randomUUID();
    private final UUID contractId = UUID.randomUUID();
    private final UUID patientId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        therapistRepository = mock(TherapistRepository.class);
        sheduleRepository = mock(SheduleRepository.class);
        service = new CurrentUserService(therapistRepository, sheduleRepository);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void login(String sub, String email, String... roles) {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "none")
                .subject(sub).claim("email", email).claim("preferred_username", email).build();
        List<SimpleGrantedAuthority> authorities = java.util.Arrays.stream(roles).map(SimpleGrantedAuthority::new).toList();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt, authorities));
    }

    private Therapist therapist() {
        Therapist t = new Therapist();
        t.setId(therapistId);
        return t;
    }

    @Test
    void recepcionistAcessaQualquerContrato() {
        login("sub-r", "recep@clinica", CurrentUserService.ROLE_RECEPCIONIST);
        assertDoesNotThrow(() -> service.checkContractAccess(contractId));
        verifyNoInteractions(sheduleRepository);
    }

    @Test
    void terapeutaSemVinculoRecebe403() {
        login("sub-t", "ana@clinica", CurrentUserService.ROLE_TERAPIST);
        when(therapistRepository.findByKeycloakId("sub-t")).thenReturn(therapist());
        when(sheduleRepository.existsByContractAndTherapist(contractId, therapistId)).thenReturn(false);
        when(sheduleRepository.existsByPatientAndTherapist(patientId, therapistId)).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> service.checkContractAccess(contractId));
        assertThrows(ResponseStatusException.class, () -> service.checkPatientAccess(patientId));
    }

    @Test
    void terapeutaComVinculoAcessa() {
        login("sub-t", "ana@clinica", CurrentUserService.ROLE_TERAPIST);
        when(therapistRepository.findByKeycloakId("sub-t")).thenReturn(therapist());
        when(sheduleRepository.existsByContractAndTherapist(contractId, therapistId)).thenReturn(true);

        assertDoesNotThrow(() -> service.checkContractAccess(contractId));
    }

    @Test
    void terapeutaIdentificadoPorEmailExatoQuandoSemKeycloakId() {
        login("sub-t", "ana@clinica", CurrentUserService.ROLE_TERAPIST);
        when(therapistRepository.findByKeycloakId(any())).thenReturn(null);
        when(therapistRepository.findTeamByEmail("ana@clinica")).thenReturn(therapist());

        assertEquals(therapistId, service.requireCurrentTherapist().getId());
    }

    @Test
    void usuarioQueNaoETerapeutaNemAdministrativoRecebe403() {
        login("sub-x", "x@clinica", CurrentUserService.ROLE_TERAPIST);
        when(therapistRepository.findByKeycloakId(any())).thenReturn(null);
        when(therapistRepository.findTeamByEmail(any())).thenReturn(null);

        assertThrows(ResponseStatusException.class, () -> service.checkPatientAccess(patientId));
    }

    @Test
    void terapeutaSoVeAPropriaAgenda() {
        login("sub-t", "ana@clinica", CurrentUserService.ROLE_TERAPIST);
        when(therapistRepository.findByKeycloakId("sub-t")).thenReturn(therapist());

        assertDoesNotThrow(() -> service.checkTherapistAccess(therapistId));
        assertThrows(ResponseStatusException.class, () -> service.checkTherapistAccess(UUID.randomUUID()));
    }

    @Test
    void auditNameUsaPreferredUsernameENaoOToStringDoJwt() {
        login("sub-t", "ana@clinica", CurrentUserService.ROLE_TERAPIST);
        assertEquals("ana@clinica", service.auditName());
    }
}
