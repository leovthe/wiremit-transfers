package com.wiremit.wiremit_transfers.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfers")
public class Transfer {
    // Unique transfer identifier
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID of the customer initiating the transfer
    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    // ID of the recipient receiving the money
    @Column(name = "recipient_id", nullable = false)
    private Long recipientId;

    // Amount the customer wants to send
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    // Transaction fee charged by Wiremit
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fee;

    // Total amount payable (amount + fee)
    @Column(name = "amount_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal amountTotal;

    // Current transfer status
    // PENDING, PAID, FAILED or CANCELLED
    @Column(nullable = false, length = 20)
    private String status;

    // Unique withdrawal confirmation code
    // Generated when the transfer becomes PAID
    @Column(name = "confirmation_code", unique = true, length = 20)
    private String confirmationCode;

    // Record when the transfer was created
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;


    // Default constructor required by JPA
    public Transfer() {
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

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public void setAmountTotal(BigDecimal amountTotal) {
        this.amountTotal = amountTotal;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setConfirmationCode(String confirmationCode) {
        this.confirmationCode = confirmationCode;
    }
}
