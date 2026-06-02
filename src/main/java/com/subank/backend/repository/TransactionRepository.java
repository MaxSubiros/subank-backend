package com.subank.backend.repository;

import com.subank.backend.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

    @Query("SELECT t FROM Transaction t WHERE t.sourceAccount.id = :accountId " +
            "OR t.destinationAccount.id = :accountId ORDER BY t.createdAt DESC")
    List<Transaction> findAllByAccountId(String accountId);
}