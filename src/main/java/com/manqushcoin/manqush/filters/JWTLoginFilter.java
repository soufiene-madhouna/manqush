package com.manqushcoin.manqush.filters;

import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manqushcoin.manqush.dto.request.UserLoginRequest;
import com.manqushcoin.manqush.entity.User;
import com.manqushcoin.manqush.repository.UserRepository;
import com.manqushcoin.manqush.service.UserService;
import com.manqushcoin.manqush.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.security.auth.login.AccountExpiredException;

public class JWTLoginFilter extends UsernamePasswordAuthenticationFilter {

    private static final Logger logger = LoggerFactory.getLogger(JWTLoginFilter.class);

    private final AuthenticationManager authenticationManager;
    private final ObjectMapper objectMapper;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    // ✅ Un seul constructeur propre
    public JWTLoginFilter(AuthenticationManager authenticationManager,
                          JwtUtil jwtUtil,
                          UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        this.setAuthenticationManager(authenticationManager);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response)
            throws AuthenticationException {

        if (!request.getMethod().equals("POST")) {
            throw new AuthenticationServiceException(
                "Méthode non supportée: " + request.getMethod());
        }

        try {
            UserLoginRequest loginRequest = objectMapper.readValue(
                request.getInputStream(),
                UserLoginRequest.class
            );

            String loginIdentifier = loginRequest.getUsername();
            String password = loginRequest.getPassword();

            if (loginIdentifier == null || loginIdentifier.trim().isEmpty()) {
                throw new AuthenticationServiceException("Username requis");
            }

            if (password == null || password.trim().isEmpty()) {
                throw new AuthenticationServiceException("Mot de passe requis");
            }

            // ✅ Utiliser userService au lieu de repository (déjà injecté)
            UserDetails userDetails = userService.loadUserByUsername(loginIdentifier);

            // ✅ Vérifier si le compte est actif via UserDetails
            if (!userDetails.isEnabled()) {
                throw new DisabledException("Compte désactivé");
            }

            if (!userDetails.isAccountNonLocked()) {
                throw new LockedException("Compte verrouillé");
            }

            if (!userDetails.isAccountNonExpired()) {
                throw new org.springframework.security.authentication.AccountExpiredException("Compte expiré");
            }

            UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                    loginIdentifier.trim(),
                    password.trim()
                );

            return authenticationManager.authenticate(authToken);

        } catch (DisabledException e) {
            throw new DisabledException(e.getMessage(), e);
        } catch (LockedException e) {
            throw new LockedException(e.getMessage(), e);
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException(e.getMessage(), e);
        } catch (IOException e) {
            throw new AuthenticationServiceException(
                "Erreur lecture requête: " + e.getMessage(), e);
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain chain,
                                            Authentication authResult) throws IOException {
        try {
            UserDetails userDetails = (UserDetails) authResult.getPrincipal();

            String token = jwtUtil.generateAccessToken(userDetails);
            String refreshToken = jwtUtil.generateRefreshToken(userDetails);

            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("token", token);
            responseBody.put("refresh_token", refreshToken);
            responseBody.put("type", "Bearer");
            responseBody.put("username", userDetails.getUsername());
            responseBody.put("expires_in", jwtUtil.getExpirationDateFromToken(token));

            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_OK);
            response.addHeader("Authorization", "Bearer " + token);
            response.addHeader("Refresh-Token", refreshToken);

            objectMapper.writeValue(response.getWriter(), responseBody);

        } catch (Exception e) {
            logger.error("Erreur génération token: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\": \"Erreur serveur\"}");
        }
    }

    // ✅ unsuccessfulAuthentication délègue à RestAuthenticationEntryPoint
    // via Spring Security automatiquement — pas besoin de le surcharger
}