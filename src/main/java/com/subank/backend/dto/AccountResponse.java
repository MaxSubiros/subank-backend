package com.subank.backend.dto;

import com.subank.backend.model.Account;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AccountResponse {
    private String id;
    private String iban;
    private BigDecimal balance;
    private String type;
    private boolean active;
    private LocalDateTime createdAt;

    public static AccountResponse from(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .iban(account.getIban())
                .balance(account.getBalance())
                .type(account.getType().name())
                .active(account.isActive())
                .createdAt(account.getCreatedAt())
                .build();
    }
}