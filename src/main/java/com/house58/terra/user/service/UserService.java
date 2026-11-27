package com.house58.terra.user.service;

import com.house58.terra.config.UserPrincipal;
import com.house58.terra.user.dao.UserRepository;
import com.house58.terra.user.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User syncUser(Jwt jwt) {
        String id = jwt.getClaimAsString("sub");

        return userRepository.findById(UUID.fromString(id)).orElseGet(() -> {
            // Se não existe, cria a representação local com dados do Token
            User newUser = new User();
            newUser.setKeycloakId(id);
            newUser.setEmail(jwt.getClaimAsString("email"));
            newUser.setName(jwt.getClaimAsString("name"));
            return userRepository.save(newUser);
        });
    }

    public User save(User user){

        User u = this.userRepository.findUserByEmail(user.getEmail());
        u = u == null ? new User(): u;

        if(u.getId() == null){
            u.setId(user.getId());
        }

        u.setName(user.getName());
        u.setKeycloakId(user.getKeycloakId());
        u.setStatus(user.getStatus());
        u.setStatus(true);
        u.setLastModify(Timestamp.from(Instant.now()));
        return this.userRepository.save(user);
    }
}
