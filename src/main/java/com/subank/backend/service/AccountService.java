package com.subank.backend.service;

import com.subank.backend.dto.AccountResponse;
import com.subank.backend.model.Account;
import com.subank.backend.model.User;
import com.subank.backend.repository.AccountRepository;
import com.subank.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public List<AccountResponse> getAccountsByUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuari no trobat"));

        return accountRepository.findByOwnerId(user.getId())
                .stream()
                .map(AccountResponse::from)
                .collect(Collectors.toList());
    }

    public AccountResponse getAccountById(String accountId, String email) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Compte no trobat"));

        // Verificar que el compte pertany a l'usuari autenticat
        if (!account.getOwner().getEmail().equals(email)) {
            throw new SecurityException("Accés denegat a aquest compte");
        }

        return AccountResponse.from(account);
    }
}