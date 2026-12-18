package com.house58.terra.user.dto;

/**
 * Campos que um ADMIN pode definir ao criar/editar um usuário.
 * O id nunca vem do corpo da requisição.
 */
public record UserRequest(String email, String name, String keycloakId, String preferredTheme, Boolean status) {
}
