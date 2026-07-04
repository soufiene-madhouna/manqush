package com.manqushcoin.manqush.util;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.codec.Decoder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.manqushcoin.manqush.service.UserDetailsImpl;
import com.manqushcoin.manqush.service.UserService;


import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.crypto.SecretKey;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.io.Decoders;
import java.nio.charset.StandardCharsets;
import java.security.Key;
@Component
public class JwtUtil {
    public static final String ROLE_REFRESH_TOKEN = "ROLE_REFRESH_TOKEN";

    private static final String CLAIM_KEY_USER_ID = "id";
    private static final String CLAIM_KEY_AUTHORITIES = "scope";

    @Value("${soufiene.app.jwtSecret}")
    private String secret;

    @Value("${soufiene.app.jwtExpirationMs}")
    private Long access_token_expiration;

    @Value("${soufiene.app.jwt.refreshExpirationDateInMs}")
    private Long refresh_token_expiration;

    private static Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    @Autowired
    @Lazy
    private UserService userDetailsService;

    /**
     * Génère la clé secrète pour signer les tokens
     */
    private final Object keyLock = new Object();
    private SecretKey cachedSigningKey = null;

    private SecretKey getSigningKey() {
        // Utiliser une clé en cache pour garantir la cohérence
        if (cachedSigningKey != null) {
            return cachedSigningKey;
        }
        
        synchronized (keyLock) {
            if (cachedSigningKey != null) {
                return cachedSigningKey;
            }
            
            try {
                if (secret == null || secret.trim().isEmpty()) {
                    logger.error("❌ Clé JWT non configurée dans application.properties");
                    throw new IllegalStateException("Clé JWT non configurée");
                }

                String secretKey = secret.trim();
                byte[] keyBytes;

                // Essayer Base64 d'abord
                try {
                    keyBytes = Base64.getDecoder().decode(secretKey);
                    logger.info("✅ Clé JWT chargée depuis Base64 ({} bytes)", keyBytes.length);
                } catch (IllegalArgumentException e) {
                    // Si échec Base64, utiliser le texte directement
                    keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
                    logger.info("✅ Clé JWT chargée depuis texte brut ({} bytes)", keyBytes.length);
                }

                // GARANTIR 256 bits (32 bytes) pour HS256
                if (keyBytes.length != 32) {
                    logger.warn("⚠️ Ajustement de la clé: {} bytes → 32 bytes", keyBytes.length);
                    keyBytes = adjustKeyTo32Bytes(keyBytes);
                }

                cachedSigningKey = Keys.hmacShaKeyFor(keyBytes);
                logger.info("✅ Clé de signature JWT initialisée ({} bytes)", keyBytes.length);
                
                return cachedSigningKey;
                
            } catch (Exception e) {
                logger.error("❌ Erreur critique avec la clé JWT: {}", e.getMessage(), e);
                throw new RuntimeException("Erreur de configuration JWT", e);
            }
        }
    }

    private byte[] adjustKeyTo32Bytes(byte[] originalKey) {
        byte[] adjustedKey = new byte[32];
        int originalLength = originalKey.length;
        
        if (originalLength == 32) {
            return originalKey;
        } else if (originalLength < 32) {
            // Clé trop courte - étendre en répétant
            for (int i = 0; i < 32; i++) {
                adjustedKey[i] = originalKey[i % originalLength];
            }
            logger.info("🔧 Clé étendue: {} → 32 bytes", originalLength);
        } else {
            // Clé trop longue - tronquer
            System.arraycopy(originalKey, 0, adjustedKey, 0, 32);
            logger.info("🔧 Clé tronquée: {} → 32 bytes", originalLength);
        }
        
        return adjustedKey;
    }
    public Authentication getAuthentication(String token) {
        UserDetails userDetails = this.userDetailsService.loadUserByUsername(getUsernameFromToken(token));
        return new UsernamePasswordAuthenticationToken(userDetails, "", userDetails.getAuthorities());
    }

    public String resolveToken(jakarta.servlet.http.HttpServletRequest req) {
        String bearerToken = req.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    public UserDetailsImpl getUserFromToken(String token) {
        UserDetailsImpl user;
        try {
            final Claims claims = getClaimsFromToken(token);
            Long userId = getUserIdFromToken(token);
            String username = claims.getSubject();
            List<GrantedAuthority> authorities = AuthorityUtils.commaSeparatedStringToAuthorityList((String) claims.get(CLAIM_KEY_AUTHORITIES));
            user = new UserDetailsImpl(userId, username, "password", authorities);
        } catch (Exception e) {
            logger.error("getUserFromToken error: {}", e.getMessage());
            user = null;
        }
        return user;
    }
    /**
     * Méthode de debug pour analyser un token JWT
     */
    public void debugToken(String token) {
        try {
            logger.info("=== DEBUG TOKEN JWT ===");
            logger.info("Token complet: {}", token);
            logger.info("Longueur token: {} caractères", token.length());
            
            if (token == null || token.trim().isEmpty()) {
                logger.error("❌ Token est null ou vide");
                return;
            }

            // Vérifier le format JWT (doit avoir 3 parties séparées par des points)
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                logger.error("❌ Format JWT invalide: {} parties au lieu de 3", parts.length);
                return;
            }

            try {
                // Décoder le header (partie 1)
                String headerJson = new String(Base64.getUrlDecoder().decode(parts[0]));
                logger.info("✅ Header décodé: {}", headerJson);
            } catch (Exception e) {
                logger.error("❌ Erreur décodage header: {}", e.getMessage());
            }

            try {
                // Décoder le payload (partie 2)
                String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]));
                logger.info("✅ Payload décodé: {}", payloadJson);
            } catch (Exception e) {
                logger.error("❌ Erreur décodage payload: {}", e.getMessage());
            }

            logger.info("✅ Signature (partie 3): {}...", 
                parts[2].substring(0, Math.min(20, parts[2].length())));

            // Essayer d'extraire les claims sans validation
            try {
                Claims claims = Jwts.parser()
                    .unsecured()
                    .build()
                    .parseUnsecuredClaims(token)
                    .getPayload();
                    
                logger.info("✅ Subject: {}", claims.getSubject());
                logger.info("✅ Issued At: {}", claims.getIssuedAt());
                logger.info("✅ Expiration: {}", claims.getExpiration());
                
                // Vérifier si le token est expiré
                if (claims.getExpiration() != null && claims.getExpiration().before(new Date())) {
                    logger.error("❌ Token EXPIRÉ depuis: {}", claims.getExpiration());
                }
                
            } catch (Exception e) {
                logger.error("❌ Impossible d'extraire les claims: {}", e.getMessage());
            }

            logger.info("=== FIN DEBUG TOKEN ===");
            
        } catch (Exception e) {
            logger.error("❌ Erreur lors du debug du token: {}", e.getMessage());
        }
    }
    public boolean validateJwtToken(String authToken) {
        if (authToken == null || authToken.trim().isEmpty()) {
            logger.error("Token JWT est null ou vide");
            return false;
        }

        try {
            logger.debug("Validation du token: {}...", authToken.substring(0, Math.min(50, authToken.length())));
            
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(authToken);
            
            logger.info(" Token JWT validé avec succès");
            return true;
            
        } catch (ExpiredJwtException e) {
            logger.error(" Token JWT expiré: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            logger.error("Token JWT mal formé: {}", e.getMessage());
            logger.debug("Token complet: {}", authToken);
        } catch (SignatureException e) {
            logger.error("Signature JWT invalide: {}", e.getMessage());
            logger.error("  La clé de signature ne correspond pas");
        } catch (UnsupportedJwtException e) {
            logger.error(" Token JWT non supporté: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error(" Claims JWT vides: {}", e.getMessage());
        } catch (Exception e) {
            logger.error(" Erreur inconnue validation JWT: {}", e.getMessage());
            logger.debug("Stack trace:", e);
        }
        
        return false;
    }
    public boolean validateToken(String token, UserDetails userDetails) {
        UserDetailsImpl user = (UserDetailsImpl) userDetails;
        final Long userId = getUserIdFromToken(token);
        final String username = getUsernameFromToken(token);
        logger.info("validateToken userId: {}", userId);
        logger.info("validateToken username: {}", username);

        return (userId.equals(user.getId())
                && username.equals(user.getUsername())
                && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    public Date getExpirationDateFromToken(String token) {
        Date expiration;
        try {
            final Claims claims = getClaimsFromToken(token);
            expiration = claims.getExpiration();
        } catch (Exception e) {
            expiration = null;
        }
        return expiration;
    }
    public boolean isRefreshToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return "refresh_token".equals(claims.get("type"));
    }
    public String getUsernameFromToken(String token) {
        String username;
        try {
            final Claims claims = getClaimsFromToken(token);
            username = claims.getSubject();
        } catch (Exception e) {
            username = null;
        }
        return username;
    }

    public Long getUserIdFromToken(String token) {
        Long userId;
        try {
            final Claims claims = getClaimsFromToken(token);
            userId = getUserIdFromClaims(claims);
        } catch (Exception e) {
            userId = null;
        }
        return userId;
    }

    public Claims getClaimsFromToken(String token) {
        Claims claims;
        try {
            // ✅ Nouvelle API JJWT 0.12.x
            claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            logger.error("Error parsing claims: {}", e.getMessage());
            claims = null;
        }
        return claims;
    }

    public String generateAccessToken(UserDetails userDetails) throws JsonProcessingException {
          try {
            String token = Jwts.builder()
                    .subject(userDetails.getUsername())
                    .issuedAt(new Date())
                    .expiration(new Date(System.currentTimeMillis() + access_token_expiration))
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                    .compact();
            
            logger.debug("Token généré avec succès pour: " + userDetails.getUsername());
            return token;
            
        } catch (Exception e) {
            logger.error("Erreur lors de la génération du token: " + e.getMessage(), e);
            throw new RuntimeException("Erreur de génération du token", e);
        }
    }

    private String generateToken(String subject, Map<String, Object> claims, Long expiration) {
        // ✅ Nouvelle API JJWT 0.12.x
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .id(UUID.randomUUID().toString())
                .issuedAt(new Date())
                .expiration(generateExpirationDate(expiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + access_token_expiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    private Date generateExpirationDate(Long expiration) {
        return new Date(System.currentTimeMillis() + expiration);
    }

    private Map<String, Object> generateClaims(UserDetailsImpl user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_KEY_USER_ID, user.getId());
        return claims;
    }

    private List<String> authoritiesToArray(final Collection<? extends GrantedAuthority> authorities) {
        List<String> list = new ArrayList<>();
        for (GrantedAuthority ga : authorities) {
            list.add(ga.getAuthority());
        }
        return list;
    }

    public String generateRefreshToken(UserDetails userDetails) throws JsonProcessingException {
        UserDetailsImpl user = (UserDetailsImpl) userDetails;
        Map<String, Object> claims = generateClaims(user);
        claims.put(CLAIM_KEY_AUTHORITIES, "refresh_token");
        claims.put("scope", "refresh");
        return generateToken(user.getUsername(), claims, refresh_token_expiration);
    }

    private Long getUserIdFromClaims(Claims claims) {
        try {
            Object idObj = claims.get(CLAIM_KEY_USER_ID);
            if (idObj instanceof Integer) {
                return ((Integer) idObj).longValue();
            } else if (idObj instanceof Long) {
                return (Long) idObj;
            } else if (idObj instanceof String) {
                return Long.parseLong((String) idObj);
            } else {
                logger.warn("Type de userId inattendu dans le token : {}", idObj);
                return null;
            }
        } catch (Exception e) {
            logger.error("Erreur lors de l'extraction de l'ID utilisateur depuis les claims : {}", e.getMessage());
            return null;
        }
    }
    @PostConstruct
    public void validateKey() {
        try {
            SecretKey key = getSigningKey();
            logger.info("✅ Clé JWT chargée avec succès");
            logger.info("✅ Algorithme: {}", key.getAlgorithm());
            logger.info("✅ Format: {}", key.getFormat());
            
            // Test de génération et validation
            String testToken = Jwts.builder()
                    .subject("test")
                    .issuedAt(new Date())
                    .expiration(new Date(System.currentTimeMillis() + 60000))
                    .signWith(key, Jwts.SIG.HS256)
                    .compact();
            
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(testToken);
                    
            logger.info("✅ Test de signature JWT RÉUSSI");
            
        } catch (Exception e) {
            logger.error(" Test de signature JWT ÉCHOUÉ: {}", e.getMessage());
            throw new RuntimeException("La clé JWT n'est pas valide", e);
        }
    }
}
