package com.house58.terra.user.controller;

import com.house58.terra.user.dao.UserRepository;
import com.house58.terra.user.entity.User;
import com.house58.terra.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.sql.Timestamp;
import java.time.Instant;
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

    @PostMapping("/save-user")
    private User save(@RequestBody User user){
        return this.userService.save(user);
    }
    @PutMapping("/{userId}")
    private User update(@PathVariable UUID userId, @RequestBody User user){
        user.setId(userId);
        return this.userService.save(user);
    }
    @DeleteMapping("/delete-user")
    private User delete(@RequestBody User user){
        user.setStatus(false);
        return this.userRepository.save(user);
    }

    @GetMapping
    private List<User> findAll(){
        return this.userRepository.findAll();
    }


    @GetMapping("/id/{userId}")
    private User findById(@PathVariable UUID userId){
        return this.userRepository.getById(userId);
    }

    @GetMapping("/email/{email}")
    private User findById(@PathVariable String email){
        return this.userRepository.findUserByEmail(email);
    }


}
