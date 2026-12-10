package com.wiremit.wiremit_transfers.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransferResponse {

    // Unique transfer identifier
    private Long id;

    // ID of the customer who initiated the transfer
    private Long customerId;

    // ID of the recipient receiving the money
    private Long recipientId;

    // Amount the customer wants to send
    private BigDecimal amount;

    // Transaction fee charged by Wiremit
    private BigDecimal fee;

    // Total amount payable (amount + fee)
    private BigDecimal amountTotal;

    // Current transfer status
    // PENDING, PAID, FAILED or CANCELLED
    private String status;

    // Code used by the recipient to collect the money
    // Only available when the transfer is PAID
    private String confirmationCode;

    // Date and time the transfer was created
    private LocalDateTime createdAt;

    // Constructor used to create a transfer response
    public TransferResponse(
            Long id,
            Long customerId,
            Long recipientId,
            BigDecimal amount,
            BigDecimal fee,
            BigDecimal amountTotal,
            String status,
            String confirmationCode,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.customerId = customerId;
        this.recipientId = recipientId;
        this.amount = amount;
        this.fee = fee;
        this.amountTotal = amountTotal;
        this.status = status;
        this.confirmationCode = confirmationCode;
        this.createdAt = createdAt;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public BigDecimal getAmountTotal() {
        return amountTotal;
    }

    public String getStatus() {
        return status;
    }

    public String getConfirmationCode() {
        return confirmationCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

}
