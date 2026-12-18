package com.house58.terra.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    public static final String RECEPCIONIST = "RECEPCIONIST";
    public static final String ADMINASSISTANT = "ADMINASSISTANT";
    public static final String TERAPIST = "TERAPIST";
    public static final String ADMIN = "ADMIN";
    private final JwtConverter jwtConverter;

    public SecurityConfig(JwtConverter jwtConverter) {
        this.jwtConverter = jwtConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
       /*
        http
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().authenticated()
                )

                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();*/
        http.authorizeHttpRequests((authz) ->
                authz
                        // Dados do próprio usuário: qualquer perfil. O restante de /user/** é só ADMIN.
                        .requestMatchers(HttpMethod.GET, "/user/me").hasAnyRole(ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.PUT, "/user/me").hasAnyRole(ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers("/user/**").hasRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/anamnesis/**").hasAnyRole(ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/contract/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/healthinsurance/**").hasAnyRole(ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/healthinsurance").hasAnyRole(ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/modality/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/checking/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/register-appointment/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/patient/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/patient/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/responsible/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/prontuario/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/session/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/schedule/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/schedule/active").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/schedule/active-terapist").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)

                        .requestMatchers(HttpMethod.DELETE, "/schedule/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/therapy/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/therapy/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/team/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/anamnesis/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/contract/**").hasAnyRole(ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/contract/patiente/**").hasAnyRole(ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/healthinsurance/**").hasAnyRole(ADMIN,ADMINASSISTANT, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/service-package/**").hasAnyRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/inflow/**").hasAnyRole(ADMIN, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/payment/**").hasAnyRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/financialflow/**").hasAnyRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/closing/**").hasAnyRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/bankaccount/**").hasAnyRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/modality/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.GET, "/service-package/**").hasAnyRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/checking/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/register-appointment/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/healthinsurance/**").hasAnyRole(ADMIN,ADMINASSISTANT, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/patient/**").hasAnyRole(ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/responsible/**").hasAnyRole(ADMIN,ADMINASSISTANT, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/prontuario/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/session/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/session/registerSession/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/schedule/**/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/schedule/**").hasAnyRole(ADMIN,ADMINASSISTANT, TERAPIST, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/therapy/**").hasAnyRole(ADMIN,ADMINASSISTANT, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/team/**").hasAnyRole(ADMIN,ADMINASSISTANT, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/inflow/**").hasAnyRole(ADMIN, RECEPCIONIST)
                        .requestMatchers(HttpMethod.POST, "/payment/**").hasAnyRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/bankaccount/**").hasAnyRole(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/closing/**").hasAnyRole(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/contract/patiente/**").hasAnyRole(ADMIN, ADMINASSISTANT, TERAPIST, RECEPCIONIST));

        http.sessionManagement(sess -> sess.sessionCreationPolicy(
                SessionCreationPolicy.STATELESS));
        http.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter)));

        return http.build();

        /*
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/**").hasRole("ADMIN") // Exige ROLE_ADMIN
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );
        return http.build();
*/

    }

    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter() {
        JwtAuthenticationConverter jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess == null || !realmAccess.containsKey("roles")) {
                return List.of();
            }
            List<String> roles = (List<String>) realmAccess.get("roles");
            return roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .collect(Collectors.toList());
        });
        return jwtConverter;
    }
}