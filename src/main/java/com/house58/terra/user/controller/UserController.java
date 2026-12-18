package com.house58.terra.user.controller;

import com.house58.terra.user.dao.UserRepository;
import com.house58.terra.user.dto.UserPreferencesRequest;
import com.house58.terra.user.dto.UserRequest;
import com.house58.terra.user.entity.User;
import com.house58.terra.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserRepository userRepository;
    private final UserService userService;

    public UserController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    // ----- Próprio usuário (qualquer perfil autenticado) -----

    @GetMapping("/me")
    public User me(@AuthenticationPrincipal Jwt jwt){
        return this.userService.syncUser(jwt);
    }

    @PutMapping("/me")
    public User updateMe(@AuthenticationPrincipal Jwt jwt, @RequestBody UserPreferencesRequest request){
        return this.userService.updatePreferences(jwt, request);
    }

    // ----- Administração de usuários (somente ADMIN) -----

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/save-user")
    public User save(@RequestBody UserRequest request){
        return this.userService.create(request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}")
    public User update(@PathVariable UUID userId, @RequestBody UserRequest request){
        return this.userService.update(userId, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{userId}")
    public User delete(@PathVariable UUID userId){
        return this.userService.deactivate(userId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<User> findAll(){
        return this.userRepository.findAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/id/{userId}")
    public User findById(@PathVariable UUID userId){
        return this.userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/email/{email}")
    public User findByEmail(@PathVariable String email){
        User user = this.userRepository.findUserByEmail(email);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado");
        }
        return user;
    }
}
