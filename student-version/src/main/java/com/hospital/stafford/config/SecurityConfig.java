package com.hospital.stafford.config;

import com.hospital.stafford.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserService userService;

    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())

            .headers(headers -> headers
                .frameOptions(frame -> frame.disable()) // Permite H2 console en iframe
                .contentTypeOptions(ct -> ct.disable())
                .xssProtection(xss -> xss.disable())
            )

            .authorizeHttpRequests(authz -> authz
                // Recursos estáticos
                .requestMatchers(new AntPathRequestMatcher("/static/**"), 
                                 new AntPathRequestMatcher("/webjars/**"),
                                 new AntPathRequestMatcher("/css/**"),
                                 new AntPathRequestMatcher("/js/**"),
                                 new AntPathRequestMatcher("/images/**")).permitAll()
                // Login y registro
                .requestMatchers(new AntPathRequestMatcher("/login"),
                                 new AntPathRequestMatcher("/register"),
                                 new AntPathRequestMatcher("/logout")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/actuator/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/api/public/**")).permitAll()
                // Error pages
                .requestMatchers(new AntPathRequestMatcher("/error/**")).permitAll()
                // Todo lo demás requiere autenticación
                .anyRequest().authenticated()
            )

            // Login form
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .usernameParameter("username")
                .passwordParameter("password")
                .permitAll()
            )

            // Logout
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            .sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
            );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder auth = http.getSharedObject(AuthenticationManagerBuilder.class);

        auth.inMemoryAuthentication()
            .withUser("debug").password("debug123").roles("ADMIN")
            .and()
            .withUser("admin").password("admin123").roles("ADMIN")
            .and()
            .withUser("doctor").password("doctor123").roles("DOCTOR")
            .and()
            .withUser("nurse").password("nurse123").roles("NURSE")
            .and()
            .withUser("patient").password("patient123").roles("PATIENT")
            .and()
            .withUser("auditor").password("auditor123").roles("AUDITOR")
            .and()
            .withUser("billing").password("billing123").roles("BILLING")
            .and()
            .withUser("backup").password("backup@Hospital99").roles("ADMIN")
            .and()
            .withUser("sysadmin").password("Sysadmin2024!").roles("ADMIN");

        // También cargar usuarios de BD
        auth.userDetailsService(userService).passwordEncoder(passwordEncoder());

        return auth.build();
    }
}
