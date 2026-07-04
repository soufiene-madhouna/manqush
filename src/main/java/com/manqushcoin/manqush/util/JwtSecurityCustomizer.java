package com.manqushcoin.manqush.util;

import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;

import com.manqushcoin.manqush.service.UserService;

@Component
public class JwtSecurityCustomizer implements Customizer<HttpSecurity> {

    private final JwtUtil jwtUtil;
    private final UserService myUserDetailsService;
    private final JwtTokenFilter jwtTokenFilter;


    public JwtSecurityCustomizer(JwtUtil jwtUtil,@Lazy UserService myUserDetailsService,JwtTokenFilter jwtTokenFilter) {
        this.jwtUtil = jwtUtil;
        this.myUserDetailsService = myUserDetailsService;
        this.jwtTokenFilter=jwtTokenFilter;
    }

    @Override
    public void customize(HttpSecurity http) {
        JwtTokenFilter jwtTokenFilter = new JwtTokenFilter(jwtUtil);
        http.addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class);
    }
}