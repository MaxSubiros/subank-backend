package com.subank.backend.service;

import com.subank.backend.dto.TransactionResponse;
import com.subank.backend.dto.TransferRequest;
import com.subank.backend.model.Account;
import com.subank.backend.model.Transaction;
import com.subank.backend.repository.AccountRepository;
import com.subank.backend.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public TransactionResponse transfer(TransferRequest request, String userEmail) {
        Account source = accountRepository.findById(request.getSourceAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Compte origen no trobat"));

        // Verificar propietat
        if (!source.getOwner().getEmail().equals(userEmail)) {
            throw new SecurityException("No tens permís sobre aquest compte");
        }

        Account destination = accountRepository.findByIban(request.getDestinationIban())
                .orElseThrow(() -> new IllegalArgumentException("IBAN destí no trobat"));

        if (!source.isActive() || !destination.isActive()) {
            throw new IllegalStateException("Un dels comptes no està actiu");
        }

        if (source.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalStateException("Saldo insuficient");
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("L'import ha de ser positiu");
        }

        // Executar transferència
        source.setBalance(source.getBalance().subtract(request.getAmount()));
        destination.setBalance(destination.getBalance().add(request.getAmount()));
        accountRepository.save(source);
        accountRepository.save(destination);
        accountRepository.flush();

        var transaction = Transaction.builder()
                .amount(request.getAmount())
                .description(request.getDescription())
                .status(Transaction.TransactionStatus.COMPLETED)
                .sourceAccount(source)
                .destinationAccount(destination)
                .processedAt(LocalDateTime.now())
                .build();

        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    public List<TransactionResponse> getTransactionsByAccount(String accountId, String userEmail) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Compte no trobat"));

        if (!account.getOwner().getEmail().equals(userEmail)) {
            throw new SecurityException("Accés denegat");
        }

        return transactionRepository.findAllByAccountId(accountId)
                .stream()
                .map(TransactionResponse::from)
                .collect(Collectors.toList());
    }
}