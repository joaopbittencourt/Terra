package com.house58.terra.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Regras de acesso por rota. A primeira regra que casar com a requisição é a que vale,
 * por isso as rotas mais restritas vêm antes das mais genéricas do mesmo prefixo.
 * Qualquer rota não listada é negada (denyAll no final).
 *
 * O controle fino (vínculo terapeuta x paciente, ações só de ADMIN) fica nos controllers
 * via @PreAuthorize e CurrentUserService.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    public static final String RECEPCIONIST = "RECEPCIONIST";
    public static final String ADMINASSISTANT = "ADMINASSISTANT";
    public static final String TERAPIST = "TERAPIST";
    public static final String ADMIN = "ADMIN";

    private static final String[] ALL = {ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST};
    private static final String[] OFFICE = {ADMIN, ADMINASSISTANT, RECEPCIONIST};
    private static final String[] MANAGEMENT = {ADMIN, ADMINASSISTANT};

    private final JwtConverter jwtConverter;

    public SecurityConfig(JwtConverter jwtConverter) {
        this.jwtConverter = jwtConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authz -> authz
                // ---------- Usuários
                .requestMatchers(HttpMethod.GET, "/user/me").hasAnyRole(ALL)
                .requestMatchers(HttpMethod.PUT, "/user/me").hasAnyRole(ALL)
                .requestMatchers("/user/**").hasRole(ADMIN)

                // ---------- Financeiro (somente ADMIN; recepção registra entradas)
                .requestMatchers(HttpMethod.GET, "/inflow/**").hasAnyRole(ADMIN, RECEPCIONIST)
                .requestMatchers(HttpMethod.POST, "/inflow/**").hasAnyRole(ADMIN, RECEPCIONIST)
                .requestMatchers("/payment/**", "/financialflow/**", "/closing/**", "/bankaccount/**", "/service-package/**")
                    .hasRole(ADMIN)

                // ---------- Equipe
                .requestMatchers(HttpMethod.GET, "/team/**").hasAnyRole(ALL)
                .requestMatchers(HttpMethod.POST, "/team/**").hasAnyRole(OFFICE)
                .requestMatchers(HttpMethod.DELETE, "/team/**").hasRole(ADMIN)

                // ---------- Cadastros de apoio
                .requestMatchers(HttpMethod.GET, "/therapy/**", "/modality/**", "/healthinsurance", "/healthinsurance/**")
                    .hasAnyRole(ALL)
                .requestMatchers(HttpMethod.POST, "/therapy/**", "/healthinsurance/**").hasAnyRole(OFFICE)
                .requestMatchers(HttpMethod.POST, "/modality/**").hasAnyRole(ALL)
                .requestMatchers(HttpMethod.DELETE, "/therapy/**", "/modality/**", "/healthinsurance/**")
                    .hasAnyRole(MANAGEMENT)

                // ---------- Pacientes, contratos e responsáveis
                .requestMatchers(HttpMethod.GET, "/patient/**", "/contract/**", "/responsible/**", "/anamnesis/**")
                    .hasAnyRole(ALL)
                .requestMatchers(HttpMethod.POST, "/patient/**", "/contract/**").hasAnyRole(ALL)
                .requestMatchers(HttpMethod.POST, "/responsible/**").hasAnyRole(OFFICE)
                .requestMatchers(HttpMethod.DELETE, "/patient/**").hasAnyRole(OFFICE)

                // ---------- Agenda, sessões e prontuário
                .requestMatchers(HttpMethod.GET, "/schedule/**", "/session/**", "/prontuario/**", "/checking/**",
                        "/register-appointment/**").hasAnyRole(ALL)
                .requestMatchers(HttpMethod.POST, "/schedule/**", "/session/**", "/prontuario/**", "/checking/**",
                        "/register-appointment/**").hasAnyRole(ALL)
                .requestMatchers(HttpMethod.DELETE, "/schedule/**").hasAnyRole(ALL)

                // ---------- Todo o resto é negado
                .anyRequest().denyAll());

        http.sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter)));

        return http.build();
    }

    /**
     * Decodificador JWT que, além de assinatura, validade e emissor, exige que o token tenha
     * sido emitido para um dos clients permitidos (claim azp ou aud). Sem isso, um token do
     * mesmo realm emitido para qualquer outro client seria aceito pela API.
     *
     * Configure com JWT_ALLOWED_CLIENTS (lista separada por vírgula). Padrão: terra-app.
     */
    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuer,
            @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}") String jwkSetUri,
            @Value("${security.jwt.allowed-clients:terra-app}") String allowedClients) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                clientValidator(allowedClients)));
        return decoder;
    }

    static OAuth2TokenValidator<Jwt> clientValidator(String allowedClients) {
        Set<String> allowed = Arrays.stream(allowedClients.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        OAuth2Error error = new OAuth2Error("invalid_token", "Token não foi emitido para esta API", null);

        return jwt -> {
            String azp = jwt.getClaimAsString("azp");
            List<String> aud = jwt.getAudience();
            boolean ok = (azp != null && allowed.contains(azp))
                    || (aud != null && aud.stream().anyMatch(allowed::contains));
            return ok ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(error);
        };
    }
}
