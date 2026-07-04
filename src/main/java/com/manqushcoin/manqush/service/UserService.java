package com.manqushcoin.manqush.service;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.manqushcoin.manqush.dto.request.UserRequest;
import com.manqushcoin.manqush.entity.Account;
import com.manqushcoin.manqush.entity.Role;
import com.manqushcoin.manqush.entity.TypeKyc;
import com.manqushcoin.manqush.entity.User;
import com.manqushcoin.manqush.mapper.AccountMapper;
import com.manqushcoin.manqush.mapper.UserMapper;
import com.manqushcoin.manqush.repository.AccountRepository;
import com.manqushcoin.manqush.repository.UserRepository;
import com.manqushcoin.manqush.util.JwtUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    private final AccountService accountService;
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtUtil jwtTokenUtil;
    // ✅ Injection par constructeur (sans @Autowired)



    /**
     * Méthode utilisée par Spring Security pour charger un utilisateur
     * lors du processus d'authentification.
     */
    @Override
    public UserDetails loadUserByUsername(String loginIdentifier) throws DisabledException {
    	logger.info("=== RECHERCHE UTILISATEUR ===");
        logger.info("Identifiant de recherche: " + loginIdentifier);

        // Chercher par username
        Optional<User> userByUsername = userRepository.findByUsername(loginIdentifier);
        if (userByUsername.isPresent()) {
            User user = userByUsername.get();
            if (!user.isActive()) {
                logger.warn("✗ Utilisateur inactif: " + user.getUsername());
                throw new DisabledException("Votre compte est désactivé. Veuillez contacter l’administrateur.");
            }
            logger.info("✓ Utilisateur trouvé par USERNAME");
            logger.info("Username: " + user.getUsername());
            logger.info("Email: " + user.getEmail());
            logger.info("Active: " + user.isActive());
            logger.info("Password hash: " + user.getPassword());
            return UserDetailsImpl.build(user);
        }

        // Chercher par email
        Optional<User> userByEmail = userRepository.findByEmail(loginIdentifier);
        if (userByEmail.isPresent()) {
            User user = userByEmail.get();
            if (!user.isActive()) {
                logger.warn("✗ Utilisateur inactif: " + user.getUsername());
                throw new DisabledException("Votre compte est désactivé. Veuillez contacter l’administrateur.");
            }
            logger.info("✓ Utilisateur trouvé par EMAIL");
            logger.info("Username: " + user.getUsername());
            logger.info("Email: " + user.getEmail());
            logger.info("Active: " + user.isActive());
            logger.info("Password hash: " + user.getPassword());
            return UserDetailsImpl.build(user);
        }

        logger.error("✗ AUCUN utilisateur trouvé avec l'identifiant: " + loginIdentifier);
        throw new UsernameNotFoundException("Utilisateur non trouvé: " + loginIdentifier);
   }
    
    public Map<String, String> refreshToken(String refreshToken) throws JsonProcessingException {
    	if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new IllegalArgumentException("Refresh token manquant");
        }

        if (!jwtTokenUtil.validateJwtToken(refreshToken)) {
            throw new SecurityException("Refresh token invalide ou expiré");
        }

        UserDetailsImpl userDetails = jwtTokenUtil.getUserFromToken(refreshToken);
        if (userDetails == null) {
            throw new SecurityException("Utilisateur introuvable dans le token");
        }

       

        // ✅ Génération des nouveaux tokens
        String newAccessToken = this.jwtTokenUtil.generateAccessToken(userDetails);
        String newRefreshToken = this.jwtTokenUtil.generateRefreshToken(userDetails);

        Map<String, String> tokens = new HashMap<>();
        tokens.put("tokenType", "Bearer");
        tokens.put("accessToken", newAccessToken);
        tokens.put("refreshToken", newRefreshToken);

        return tokens;
    }
    /**
     * Crée un nouvel utilisateur (mot de passe encodé automatiquement)
     */
    public User createUser(UserRequest request ) {
        User user =this.userMapper.toUserModel(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        if(request.getRoles().isEmpty()|| request.getRoles() == null) {
        	Set<Role> roles=new HashSet<>();;
        	roles.add(Role.ROLE_USER);
            user.setRoles(roles);
        }
        this.userRepository.save(user);
        AccountRepository accountRepository ;
        Account account = new Account();
        account.setUser(user);
        account.setBalance(0.0);
        account.setNumber("ACC-" + java.util.UUID.randomUUID().toString().substring(0, 8));
        account.setCreatedAt(new java.util.Date());

        Account saved = this.accountRepository.save(account);
        this.accountMapper.toResponse(saved);
        return user;
    }

    /**
     * Met à jour les informations de l’utilisateur.
     */
    public User updateUser(Long id, String email, Set<Role> role, boolean isActive) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable avec l’ID : " + id));

        user.setEmail(email);
        user.setRoles(role);
        user.setActive(isActive);
        return userRepository.save(user);
    }

    /**
     * Modifie le mot de passe d’un utilisateur.
     */
    public void changePassword(Long id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Retourne tous les utilisateurs.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Retourne un utilisateur.
     */
    public User getUserById(Long id) {
    	return this.userRepository.getById(id);
    }
    /**
     * Active ou désactive un utilisateur.
     */
    public void setUserActive(Long id, boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        if(active) {
        	user.setKycStatus(TypeKyc.APPROVED);
        }
        user.setActive(active);
        userRepository.save(user);
    }
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Aucun utilisateur authentifié");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof UserDetails userDetails) {
            // Si ton UserDetailsImpl contient un champ ID
            return ((UserDetailsImpl) userDetails).getId();
        } else {
            throw new RuntimeException("Impossible de récupérer l'utilisateur courant");
        }
    }
}