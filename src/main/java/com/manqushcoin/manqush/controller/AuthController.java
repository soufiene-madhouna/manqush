package com.manqushcoin.manqush.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.manqushcoin.manqush.common.ServerResponse;
import com.manqushcoin.manqush.dto.request.UserRequest;
import com.manqushcoin.manqush.entity.User;
import com.manqushcoin.manqush.service.UserService;

import io.swagger.v3.oas.annotations.tags.Tag;

@CrossOrigin
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Utilisateur", description = "Gestion des utilisateurs")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }
	 @PostMapping("/refresh")
	    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
	        try {

	            String refreshToken = request.get("refresh_token");
	            Map<String, String> tokens =this.userService.refreshToken(refreshToken);
	            return ResponseEntity.ok(ServerResponse.createBySuccess(tokens));
	        } catch (IllegalArgumentException e) {
	            return ResponseEntity.badRequest().body(ServerResponse.createByErrorMessage(e.getMessage()));
	        } catch (SecurityException e) {
	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ServerResponse.createByErrorMessage(e.getMessage()));
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ServerResponse.createByErrorMessage("Erreur interne du serveur"));
	        }
	    }
	 
	 @PostMapping("/create")
	    public ResponseEntity<User> createUser(@RequestBody UserRequest request) {
	    	User createdUser=  this.userService.createUser(request);
	        return ResponseEntity.ok(createdUser);

	    }
}
