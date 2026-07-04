package com.manqushcoin.manqush.util;


import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.manqushcoin.manqush.service.UserDetailsImpl;
@Component
public class SecurityUtils {

    public static Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetailsImpl userDetails)) {
            throw new RuntimeException("Aucun utilisateur authentifié");
        }
        return userDetails.getId();
    }
}