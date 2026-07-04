package com.manqushcoin.manqush.util;

import com.manqushcoin.manqush.filters.JWTLoginFilter;
import com.manqushcoin.manqush.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.catalina.core.ApplicationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(JWTLoginFilter.class);

    private final JwtUtil jwtUtil;
    private UserService userService;

    @Autowired
    public JwtTokenFilter(JwtUtil jwtUtil,UserService userService) {
        this.jwtUtil = jwtUtil;
        this.userService=userService;
    }
    public JwtTokenFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;

    }
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

final String requestURI = request.getRequestURI();
        
        // Ignorer les routes publiques
        if (isPublicRoute(requestURI)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = extractTokenFromHeader(request);
            
            if (token == null) {
                logger.debug("🔐 Aucun token JWT pour: {}", requestURI);
                setAnonymousContext();
                filterChain.doFilter(request, response);
                return;
            }

            logger.debug("🔍 Validation du token pour: {}", requestURI);

            if (!jwtUtil.validateJwtToken(token)) {
                logger.warn("❌ Token JWT invalide pour: {}", requestURI);
                setAnonymousContext();
                filterChain.doFilter(request, response);
                return;
            }

            String username = jwtUtil.getUsernameFromToken(token);
            if (username == null) {
                logger.warn("❌ Impossible d'extraire le username");
                filterChain.doFilter(request, response);
                return;
            }

            // ✅ UserService est garanti non-null (injection par constructeur)
            UserDetails userDetails = userService.loadUserByUsername(username);
            
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            logger.debug("✅ Utilisateur authentifié: {} pour {}", username, requestURI);

        } catch (UsernameNotFoundException e) {
            logger.error("❌ Utilisateur non trouvé: {}", e.getMessage());
        } catch (Exception e) {
            logger.error("❌ Erreur authentification JWT: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
    private String extractTokenFromHeader(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    private boolean isPublicRoute(String requestURI) {
        return requestURI.startsWith("/api/users/refresh") ||
               requestURI.startsWith("/api/admin/") ||
               requestURI.startsWith("/api/debug/") ||
               requestURI.startsWith("/h2-console/") ||
               requestURI.equals("/error");
    }
    private void setAnonymousContext() {
        SecurityContextHolder.getContext().setAuthentication(
            new AnonymousAuthenticationToken(
                "anonymousKey",                        // clé unique pour l'anonyme
                "anonymousUser",                        // principal
                AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS") // rôles
            )
        );
    }
}
