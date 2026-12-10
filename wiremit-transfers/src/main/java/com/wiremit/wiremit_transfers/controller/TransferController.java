package com.wiremit.wiremit_transfers.controller;


import com.wiremit.wiremit_transfers.dto.CreateTransferRequest;
import com.wiremit.wiremit_transfers.dto.TransferResponse;
import com.wiremit.wiremit_transfers.entity.Transfer;
import com.wiremit.wiremit_transfers.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class TransferController {

    private final TransferService transferService;

    // Constructor injection of TransferService
    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    // Create a new transfer
    @PostMapping("/transfers")
    public ResponseEntity<TransferResponse> createTransfer(
            @Valid @RequestBody CreateTransferRequest request
    ) {

        // Pass the request details to the service
        Transfer transfer = transferService.createTransfer(
                request.getCustomerId(),
                request.getRecipientId(),
                request.getAmount()
        );

        // Return the created transfer with HTTP 201 CREATED
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(transfer));
    }

    // Get a transfer by ID
    @GetMapping("/transfers/{id}")
    public ResponseEntity<TransferResponse> getTransfer(
            @PathVariable Long id
    ) {

        // Retrieve the transfer using its ID
        Transfer transfer = transferService.getTransfer(id);

        return ResponseEntity.ok(toResponse(transfer));
    }

    // Cancel a transfer
    @PatchMapping("/transfers/{id}/cancel")
    public ResponseEntity<TransferResponse> cancelTransfer(
            @PathVariable Long id
    ) {

        // Ask the service to cancel the transfer
        Transfer transfer = transferService.cancelTransfer(id);

        return ResponseEntity.ok(toResponse(transfer));
    }

    // Get all transfers belonging to a customer
    @GetMapping("/customers/{id}/transfers")
    public ResponseEntity<List<TransferResponse>> getCustomerTransfers(
            @PathVariable Long id,
            @RequestParam(required = false) String status
    ) {

        // Retrieve customer transfers and convert each entity into a DTO
        List<TransferResponse> transfers = transferService
                .getCustomerTransfers(id, status)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(transfers);
    }

    // Convert Transfer entity into TransferResponse DTO
    private TransferResponse toResponse(Transfer transfer) {

        return new TransferResponse(
                transfer.getId(),
                transfer.getCustomerId(),
                transfer.getRecipientId(),
                transfer.getAmount(),
                transfer.getFee(),
                transfer.getAmountTotal(),
                transfer.getStatus(),
                transfer.getConfirmationCode(),
                transfer.getCreatedAt()
        );
    }
}
