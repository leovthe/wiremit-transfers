package com.wiremit.wiremit_transfers.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CreateTransferRequest {

    // ID of the customer initiating the transfer
    @NotNull(message = "Customer ID is required")
    private Long customerId;

    // ID of the recipient receiving the money
    @NotNull(message = "Recipient ID is required")
    private Long recipientId;

    // Amount the customer wants to send
    // Minimum is USD 10.00 and maximum is USD 1,000.00
    @NotNull(message = "Transfer amount is required")
    @DecimalMin(value = "10.00", message = "Minimum transfer amount is 10.00")
    @DecimalMax(value = "1000.00", message = "Maximum transfer amount is 1000.00")
    @Digits(
            integer = 10,
            fraction = 2,
            message = "Amount must have no more than 2 decimal places"
    )
    private BigDecimal amount;

    // Getters
    public Long getCustomerId() {
        return customerId;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    // Setters
    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}

