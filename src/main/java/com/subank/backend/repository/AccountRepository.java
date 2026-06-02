package com.subank.backend.repository;

import com.subank.backend.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, String> {
    List<Account> findByOwnerId(String userId);
    Optional<Account> findByIban(String iban);
    boolean existsByIban(String iban);
}