package com.subank.backend.service;

import com.subank.backend.config.JwtService;
import com.subank.backend.dto.*;
import com.subank.backend.model.Account;
import com.subank.backend.model.User;
import com.subank.backend.repository.AccountRepository;
import com.subank.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Aquest email ja està registrat");
        }
        if (userRepository.existsByNif(request.getNif())) {
            throw new IllegalArgumentException("Aquest NIF ja està registrat");
        }

        var user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .nif(request.getNif())
                .role(User.UserRole.USER)
                .build();

        userRepository.save(user);

        // Crear compte corrent per defecte
        var account = Account.builder()
                .iban(generateIban())
                .balance(java.math.BigDecimal.ZERO)
                .type(Account.AccountType.CHECKING)
                .owner(user)
                .build();

        accountRepository.save(account);

        var userDetails = toUserDetails(user);
        var token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Usuari no trobat"));

        var userDetails = toUserDetails(user);
        var token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .build();
    }

    private org.springframework.security.core.userdetails.UserDetails toUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }

    private String generateIban() {
        // IBAN espanyol simplificat per al TFM: ES + 2 dígits de control + 20 dígits
        String digits = String.format("%020d", (long)(Math.random() * 1_000_000_000_000_000_000L));
        return "ES00" + digits;
    }
}