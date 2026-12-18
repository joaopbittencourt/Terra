package com.house58.terra.config;

import com.house58.terra.common.web.GlobalExceptionHandler;
import com.house58.terra.user.controller.UserController;
import com.house58.terra.user.dao.UserRepository;
import com.house58.terra.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// O registro oauth2-client faz discovery no Keycloak ao subir; não é usado pela API (resource server)
@WebMvcTest(controllers = UserController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.oauth2.client.OAuth2ClientAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.client.servlet.OAuth2ClientAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.client.servlet.OAuth2ClientWebSecurityAutoConfiguration.class})
@Import({SecurityConfig.class, JwtConverter.class, JwtConverterProperties.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = {
        "KEYCLOAK_URL=http://localhost/realms/terra",
        "KEYCLOAK_SECRET=x"
})
class SecurityRulesTest {

    @Autowired MockMvc mvc;
    @MockitoBean UserService userService;
    @MockitoBean UserRepository userRepository;

    private static org.springframework.test.web.servlet.request.RequestPostProcessor as(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test
    void semTokenRecebe401() throws Exception {
        mvc.perform(get("/user")).andExpect(status().isUnauthorized());
    }

    @Test
    void terapeutaNaoListaUsuarios() throws Exception {
        mvc.perform(get("/user").with(as("TERAPIST"))).andExpect(status().isForbidden());
    }

    @Test
    void recepcionistaNaoCriaUsuario() throws Exception {
        mvc.perform(post("/user/save-user").with(as("RECEPCIONIST"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"x@y\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminListaUsuarios() throws Exception {
        mvc.perform(get("/user").with(as("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void qualquerPerfilLeOProprioCadastro() throws Exception {
        mvc.perform(get("/user/me").with(as("TERAPIST"))).andExpect(status().isOk());
    }

    @Test
    void rotaNaoMapeadaENegada() throws Exception {
        mvc.perform(get("/guide/").with(as("ADMIN"))).andExpect(status().isForbidden());
    }

    @Test
    void validadorAceitaSoClientsPermitidos() {
        var validator = SecurityConfig.clientValidator("terra-app, terra-front");
        Jwt ok = Jwt.withTokenValue("t").header("alg", "none").claim("azp", "terra-front").build();
        Jwt okAud = Jwt.withTokenValue("t").header("alg", "none").audience(List.of("terra-app")).build();
        Jwt bad = Jwt.withTokenValue("t").header("alg", "none").claim("azp", "outro-client").build();
        assertFalse(validator.validate(ok).hasErrors());
        assertFalse(validator.validate(okAud).hasErrors());
        assertTrue(validator.validate(bad).hasErrors());
    }
}
