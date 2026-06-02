package com.subank.backend.dto;

import com.subank.backend.model.Transaction;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionResponse {
    private String id;
    private BigDecimal amount;
    private String description;
    private String status;
    private String sourceIban;
    private String destinationIban;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;

    public static TransactionResponse from(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .amount(t.getAmount())
                .description(t.getDescription())
                .status(t.getStatus().name())
                .sourceIban(t.getSourceAccount() != null ? t.getSourceAccount().getIban() : null)
                .destinationIban(t.getDestinationAccount().getIban())
                .createdAt(t.getCreatedAt())
                .processedAt(t.getProcessedAt())
                .build();
    }
}