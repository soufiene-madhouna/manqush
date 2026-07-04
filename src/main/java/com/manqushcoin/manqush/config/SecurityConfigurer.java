package com.manqushcoin.manqush.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.manqushcoin.manqush.filters.JWTLoginFilter;
import com.manqushcoin.manqush.service.UserService;
import com.manqushcoin.manqush.util.JwtSecurityCustomizer;
import com.manqushcoin.manqush.util.JwtTokenFilter;
import com.manqushcoin.manqush.util.JwtUtil;
import com.manqushcoin.manqush.util.RestAuthenticationEntryPoint;

import jakarta.servlet.http.HttpServletResponse;


@EnableWebSecurity
@Configuration(proxyBeanMethods = false) // ✅ empêche le proxy CGLIB
public class SecurityConfigurer {

    private final UserService myUserDetailsService;
    private final JwtUtil jwtUtil;
    private final JwtSecurityCustomizer jwtSecurityCustomizer;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    public SecurityConfigurer(@Lazy UserService myUserDetailsService,
                          JwtUtil jwtUtil,
                           @Lazy JwtSecurityCustomizer jwtSecurityCustomizer) {
        this.myUserDetailsService = myUserDetailsService;
        this.jwtUtil = jwtUtil;
        this.jwtSecurityCustomizer= jwtSecurityCustomizer;
		this.restAuthenticationEntryPoint = new RestAuthenticationEntryPoint();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,AuthenticationManager authManager ) throws Exception {
        
                
        JWTLoginFilter jwtLoginFilter = new JWTLoginFilter(authManager, jwtUtil, myUserDetailsService);
        JwtTokenFilter jwtTokenFilter = new JwtTokenFilter(jwtUtil,myUserDetailsService);
        jwtLoginFilter.setAuthenticationFailureHandler(customFailureHandler());

        jwtLoginFilter.setFilterProcessesUrl("/api/auth/login");

        http
        
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(ex -> ex
                    .authenticationEntryPoint(restAuthenticationEntryPoint) // 🔥 centralisation ici
                )
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/login/**").permitAll()
                    .requestMatchers("/api/admin/**").permitAll() 
                    .requestMatchers("/api/utils/**").permitAll()
                    .requestMatchers("/api/debug/**").permitAll()
                    .requestMatchers("/api/test/**").permitAll()
                    .requestMatchers("/api/users/**").authenticated()
                    .requestMatchers("/api/transactions/**").authenticated()
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/error").permitAll()
                    .requestMatchers("/favicon.ico").permitAll()
                    .requestMatchers(
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/swagger-ui.html",
                            "/swagger-resources/**",
                            "/webjars/**"
                    ).permitAll()
                .requestMatchers("/api/users/create", "/").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterAt(jwtLoginFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtTokenFilter, UsernamePasswordAuthenticationFilter.class)
            
            .cors(cors -> cors.configurationSource(request -> new CorsConfiguration().applyPermitDefaultValues()));
        jwtSecurityCustomizer.customize(http);
        return http.build();
    }
    @Bean
    public AuthenticationFailureHandler customFailureHandler() {
        return (request, response, exception) -> {
            Map<String, Object> body = new HashMap<>();

            if (exception instanceof DisabledException) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                body.put("error", "Compte désactivé");
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                body.put("error", "Échec de l'authentification");
            }

            response.setContentType("application/json");
            new ObjectMapper().writeValue(response.getWriter(), body);
        };
    }
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http,
                                                       PasswordEncoder passwordEncoder) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .userDetailsService(myUserDetailsService)
                .passwordEncoder(passwordEncoder)
                .and()
                .build();
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
   }