package com.manqushcoin.manqush.util;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.naming.AuthenticationException;
import javax.security.auth.login.AccountExpiredException;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();
  

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			org.springframework.security.core.AuthenticationException authException)
			throws IOException, ServletException {
	      Throwable cause = authException.getCause();

	        Map<String, String> errorResponse = new HashMap<>();

	        // 🔹 Compte désactivé
	        if (cause instanceof DisabledException) {
	            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
	            errorResponse.put("error", "Compte désactivé");
	            errorResponse.put("message", "Votre compte a été désactivé. Veuillez contacter l'administrateur.");

	        // 🔹 Mauvais identifiants
	        } else if (cause instanceof BadCredentialsException
	                || cause instanceof UsernameNotFoundException) {

	            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
	            errorResponse.put("error", "Échec de l'authentification");
	            errorResponse.put("message", "Nom d'utilisateur ou mot de passe incorrect");

	        // 🔹 Compte verrouillé
	        } else if (cause instanceof LockedException) {

	            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
	            errorResponse.put("error", "Compte verrouillé");
	            errorResponse.put("message", "Votre compte a été verrouillé. Veuillez réessayer plus tard.");

	        // 🔹 Compte expiré
	        } else if (cause instanceof AccountExpiredException) {

	            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
	            errorResponse.put("error", "Compte expiré");
	            errorResponse.put("message", "Votre compte a expiré. Veuillez contacter l'administrateur.");

	        // 🔹 Cas générique (souvent "unauthenticated")
	        } else {

	            response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 🔥 forcer 403
	            errorResponse.put("error", "Accès refusé");
	            errorResponse.put("message", "Authentification requise ou invalide");
	        }

	        response.setContentType("application/json;charset=UTF-8");
	        objectMapper.writeValue(response.getWriter(), errorResponse);
	        try {
	            objectMapper.writeValue(response.getWriter(), errorResponse);
	        } catch (IOException e) {
	            // Log l'erreur et laisser le conteneur gérer
	            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur de sérialisation");
	            return;
	        }
	}
}
