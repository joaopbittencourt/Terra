package com.house58.terra.user.dto;

import com.house58.terra.therapy.entity.Therapy;
import com.house58.terra.user.entity.Therapist;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Visão da equipe para perfis operacionais (terapeutas e recepção):
 * sem CPF, remuneração, percentual, data de nascimento nem agendamentos.
 */
public record TherapistSummaryDTO(
        UUID id,
        String name,
        String email,
        String phoneNumber,
        String professionalRegistration,
        Boolean active,
        List<String> sessionsId,
        Set<TherapyRef> therapies) {

    public record TherapyRef(UUID id, String name) {}

    public static TherapistSummaryDTO from(Therapist t) {
        Set<TherapyRef> therapies = t.getTherapies() == null ? Set.of()
                : t.getTherapies().stream().map(TherapistSummaryDTO::ref).collect(Collectors.toSet());
        List<String> sessions = t.getSessionsId() != null ? t.getSessionsId()
                : (t.getSession() != null ? List.of(t.getSession().split(",")) : List.of());
        return new TherapistSummaryDTO(t.getId(), t.getName(), t.getEmail(), t.getPhoneNumber(),
                t.getProfessionalRegistration(), t.getActive(), sessions, therapies);
    }

    private static TherapyRef ref(Therapy therapy) {
        return new TherapyRef(therapy.getId(), therapy.getName());
    }
}
