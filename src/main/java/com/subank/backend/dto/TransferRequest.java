package com.subank.backend.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransferRequest {
    private String sourceAccountId;
    private String destinationIban;
    private BigDecimal amount;
    private String description;
}