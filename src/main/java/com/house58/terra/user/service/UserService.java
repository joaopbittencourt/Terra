package com.house58.terra.user.service;

import com.house58.terra.user.dao.UserRepository;
import com.house58.terra.user.dto.UserPreferencesRequest;
import com.house58.terra.user.dto.UserRequest;
import com.house58.terra.user.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Busca o usuário local do token (pelo sub; depois pelo e-mail) e cria se não existir. */
    public User syncUser(Jwt jwt) {
        String sub = jwt.getSubject();
        User user = userRepository.findUserByKeycloakId(sub);
        if (user == null && jwt.getClaimAsString("email") != null) {
            user = userRepository.findUserByEmail(jwt.getClaimAsString("email"));
            if (user != null && user.getKeycloakId() == null) {
                user.setKeycloakId(sub);
                user = userRepository.save(user);
            }
        }
        if (user != null) {
            return user;
        }
        User newUser = new User();
        newUser.setKeycloakId(sub);
        newUser.setEmail(jwt.getClaimAsString("email"));
        newUser.setName(jwt.getClaimAsString("name"));
        newUser.setStatus(true);
        newUser.setLastModify(Timestamp.from(Instant.now()));
        return userRepository.save(newUser);
    }

    /** Cria um usuário ou atualiza o existente com o mesmo e-mail (uso exclusivo de ADMIN). */
    public User create(UserRequest request) {
        if (request.email() == null || request.email().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "E-mail é obrigatório");
        }
        User user = this.userRepository.findUserByEmail(request.email());
        if (user == null) {
            user = new User();
            user.setEmail(request.email());
        }
        return apply(user, request);
    }

    /** Atualiza o usuário {@code userId} (uso exclusivo de ADMIN). */
    public User update(UUID userId, UserRequest request) {
        User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
        if (request.email() != null && !request.email().isBlank()) {
            User sameEmail = this.userRepository.findUserByEmail(request.email());
            if (sameEmail != null && !sameEmail.getId().equals(userId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já usado por outro usuário");
            }
            user.setEmail(request.email());
        }
        return apply(user, request);
    }

    public User deactivate(UUID userId) {
        User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
        user.setStatus(false);
        user.setLastModify(Timestamp.from(Instant.now()));
        return this.userRepository.save(user);
    }

    /** O próprio usuário altera apenas nome e tema. */
    public User updatePreferences(Jwt jwt, UserPreferencesRequest request) {
        User user = syncUser(jwt);
        if (request.name() != null) user.setName(request.name());
        if (request.preferredTheme() != null) user.setPreferredTheme(request.preferredTheme());
        user.setLastModify(Timestamp.from(Instant.now()));
        return this.userRepository.save(user);
    }

    private User apply(User user, UserRequest request) {
        if (request.name() != null) user.setName(request.name());
        if (request.keycloakId() != null) user.setKeycloakId(request.keycloakId());
        if (request.preferredTheme() != null) user.setPreferredTheme(request.preferredTheme());
        user.setStatus(request.status() == null || request.status());
        user.setLastModify(Timestamp.from(Instant.now()));
        return this.userRepository.save(user);
    }
}
