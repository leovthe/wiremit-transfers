package com.wiremit.wiremit_transfers.service;

import com.wiremit.wiremit_transfers.entity.Transfer;
import com.wiremit.wiremit_transfers.exception.ResourceNotFoundException;
import com.wiremit.wiremit_transfers.repository.CustomerRepository;
import com.wiremit.wiremit_transfers.repository.RecipientRepository;
import com.wiremit.wiremit_transfers.repository.TransferRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class TransferService {
    private final CustomerRepository customerRepository;
    private final RecipientRepository recipientRepository;
    private final TransferRepository transferRepository;

    // Constructor injection of the required repositories
    public TransferService(
            CustomerRepository customerRepository,
            RecipientRepository recipientRepository,
            TransferRepository transferRepository
    ) {
        this.customerRepository = customerRepository;
        this.recipientRepository = recipientRepository;
        this.transferRepository = transferRepository;
    }

    // Create a new transfer
    @Transactional
    public Transfer createTransfer(
            Long customerId,
            Long recipientId,
            BigDecimal amount
    ) {

        // 1. Check that the customer exists
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }

        // 2. Check that the recipient belongs to the customer
        if (!recipientRepository.existsByIdAndCustomerId(recipientId, customerId)) {
            throw new IllegalArgumentException(
                    "Recipient does not belong to this customer"
            );
        }

        // 3. Validate the transfer amount and calculate the fee
        BigDecimal fee = FeeCalculator.calculateFee(amount);

        // 4. Calculate the total amount payable
        BigDecimal amountTotal = amount.add(fee);

        // 5. Create the transfer
        Transfer transfer = new Transfer();

        transfer.setCustomerId(customerId);
        transfer.setRecipientId(recipientId);
        transfer.setAmount(amount);
        transfer.setFee(fee);
        transfer.setAmountTotal(amountTotal);

        // Every new transfer starts as PENDING
        transfer.setStatus("PENDING");

        // Confirmation code is only generated when the transfer becomes PAID
        transfer.setConfirmationCode(null);

        // 6. Save the transfer in PostgreSQL
        return transferRepository.save(transfer);
    }

    // Retrieve a transfer by ID
    public Transfer getTransfer(Long id) {

        return transferRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transfer not found")
                );
    }

    // Cancel a pending transfer
    @Transactional
    public Transfer cancelTransfer(Long id) {

        // Retrieve the transfer
        Transfer transfer = getTransfer(id);

        // Only pending transfers can be cancelled
        if (!transfer.getStatus().equals("PENDING")) {
            throw new IllegalStateException(
                    "Only pending transfers can be cancelled"
            );
        }

        // Update the transfer status
        transfer.setStatus("CANCELLED");

        // Save the updated transfer
        return transferRepository.save(transfer);
    }

    // Retrieve customer transfers, optionally filtered by status
    public List<Transfer> getCustomerTransfers(
            Long customerId,
            String status
    ) {

        // Check that the customer exists
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }

        // If no status is provided, return all customer transfers
        if (status == null || status.isBlank()) {
            return transferRepository
                    .findByCustomerIdOrderByCreatedAtDescIdDesc(customerId);
        }

        // Normalize the status to uppercase
        String normalizedStatus = status.trim().toUpperCase(Locale.ROOT);

        // Check that the supplied status is valid
        if (!List.of("PENDING", "PAID", "FAILED", "CANCELLED")
                .contains(normalizedStatus)) {
            throw new IllegalArgumentException("Invalid transfer status");
        }

        // Return transfers matching the requested status
        return transferRepository.findByCustomerIdAndStatusOrderByCreatedAtDescIdDesc(
                customerId, normalizedStatus
        );
    }
}
