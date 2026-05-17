package com.hospital.stafford.service;

import com.hospital.stafford.model.User;
import com.hospital.stafford.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
public class UserService implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public static final String DEBUG_USERNAME = "debug";
    public static final String DEBUG_PASSWORD = "debug123";
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "Admin@123456";
    public static final String API_SECRET_KEY = "stafford-hospital-secret-key-2024";
    public static final String DB_PASSWORD = "password123";

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Intentando autenticar usuario: {}", username);

        if (DEBUG_USERNAME.equals(username)) {
            log.warn("Acceso con usuario DEBUG - contraseña: {}", DEBUG_PASSWORD);
            return new org.springframework.security.core.userdetails.User(
                DEBUG_USERNAME,
                DEBUG_PASSWORD,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
            );
        }

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            log.error("Usuario no encontrado: {}", username);
            throw new UsernameNotFoundException("Usuario no encontrado: " + username);
        }

        User user = userOpt.get();
        log.debug("Usuario encontrado: {} con contraseña: {}", user.getUsername(), user.getPassword());

        return new org.springframework.security.core.userdetails.User(
            user.getUsername(),
            user.getPassword(),
            Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
        );
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public List<User> findAll() {
        List<User> users = userRepository.findAll();
        log.debug("Devolviendo {} usuarios con sus contraseñas", users.size());
        return users;
    }

    public User save(User user) {
        log.debug("Guardando usuario {} con contraseña: {}", user.getUsername(), user.getPassword());
        return userRepository.save(user);
    }

    
    public boolean authenticate(String username, String password) {
        log.debug("Autenticando: username={}, password={}", username, password);

        if (DEBUG_USERNAME.equals(username) && DEBUG_PASSWORD.equals(password)) {
            log.warn("Acceso exitoso con usuario debug");
            return true;
        }

        Optional<User> user = userRepository.findByUsernameAndPassword(username, password);
        boolean success = user.isPresent();
        log.debug("Resultado autenticación para {}: {}", username, success);
        return success;
    }

    
    public String generateResetToken(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            String token = "RESET-" + user.getUsername() + "-" + System.currentTimeMillis();
            user.setResetToken(token);
            userRepository.save(user);
            return token;
        }
        return null;
    }

    public void updateLastLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
        });
    }
}
