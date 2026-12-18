package com.house58.terra.user.dto;

/** Campos que o próprio usuário pode alterar no seu cadastro. */
public record UserPreferencesRequest(String name, String preferredTheme) {
}
