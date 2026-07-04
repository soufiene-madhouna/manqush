package com.manqushcoin.manqush.controller;

import com.manqushcoin.manqush.common.ServerResponse;
import com.manqushcoin.manqush.dto.request.UserRequest;
import com.manqushcoin.manqush.entity.Role;
import com.manqushcoin.manqush.entity.User;
import com.manqushcoin.manqush.filters.JWTLoginFilter;
import com.manqushcoin.manqush.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;
import java.util.Set;
@CrossOrigin
@RestController
@RequestMapping("/api/users")
@Tag(name = "Utilisateur", description = "Gestion des utilisateurs")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(JWTLoginFilter.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
   
    @GetMapping("/{id}/user")
    @Operation(summary = "Récupérer un utilisateur par son ID")
    public User getUser(@PathVariable Long id) {
        // logique pour récupérer l'utilisateur
        return this.userService.getUserById(id);
    }
    

    @GetMapping("/all")
    @PreAuthorize("hasRole('ROLE_US')")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @PutMapping("/{id}/update")
    public User updateUser(@PathVariable Long id,
                           @RequestParam String email,
                           @RequestParam Set<Role> roles,
                           @RequestParam boolean isActive) {
        return userService.updateUser(id, email, roles, isActive);
    }

    @PutMapping("/{id}/password")
    public void changePassword(@PathVariable Long id,
                               @RequestParam String newPassword) {
        userService.changePassword(id, newPassword);
    }

    @PutMapping("/{id}/activate")
    public void activateUser(@PathVariable Long id) {
        userService.setUserActive(id, true);
    }

    @PutMapping("/{id}/deactivate")
    public void deactivateUser(@PathVariable Long id) {
        userService.setUserActive(id, false);
    }
}