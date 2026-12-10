
package com.wiremit.wiremit_transfers.controller;

import com.wiremit.wiremit_transfers.entity.Customer;
import com.wiremit.wiremit_transfers.entity.Recipient;
import com.wiremit.wiremit_transfers.entity.Transfer;

import com.wiremit.wiremit_transfers.repository.CustomerRepository;
import com.wiremit.wiremit_transfers.repository.RecipientRepository;
import com.wiremit.wiremit_transfers.repository.TransferRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private RecipientRepository recipientRepository;

    @Autowired
    private TransferRepository transferRepository;


    // Test successful transfer creation
    @Test
    void shouldCreateTransferSuccessfully() throws Exception {

        Customer customer = createTestCustomer();

        Recipient recipient = createTestRecipient(customer);

        String requestBody = """
                {
                    "customerId": %d,
                    "recipientId": %d,
                    "amount": 100.00
                }
                """.formatted(customer.getId(), recipient.getId());

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.fee").value(3.00))
                .andExpect(jsonPath("$.amountTotal").value(103.00))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.confirmationCode").doesNotExist());
    }


    // Test rejection of an invalid transfer amount
    @Test
    void shouldRejectTransferBelowMinimumAmount() throws Exception {

        String requestBody = """
                {
                    "customerId": 1,
                    "recipientId": 1,
                    "amount": 5.00
                }
                """;

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Minimum transfer amount is 10.00"));
    }


    // Test retrieving an existing transfer
    @Test
    void shouldRetrieveTransferSuccessfully() throws Exception {

        Transfer transfer = createTestTransfer("PENDING");

        mockMvc.perform(get("/transfers/" + transfer.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(transfer.getId()))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.amountTotal").value(103.00))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }


    // Test retrieving a transfer that does not exist
    @Test
    void shouldReturn404WhenTransferDoesNotExist() throws Exception {

        mockMvc.perform(get("/transfers/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Transfer not found"));
    }


    // Test successful cancellation of a pending transfer
    @Test
    void shouldCancelPendingTransferSuccessfully() throws Exception {

        Transfer transfer = createTestTransfer("PENDING");

        mockMvc.perform(patch("/transfers/" + transfer.getId() + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.confirmationCode").doesNotExist());
    }


    // Test rejection when cancelling a transfer that is not pending
    @Test
    void shouldReturn409WhenCancellingNonPendingTransfer() throws Exception {

        Transfer transfer = createTestTransfer("CANCELLED");

        mockMvc.perform(patch("/transfers/" + transfer.getId() + "/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Only pending transfers can be cancelled"));
    }


    // Test retrieving all transfers belonging to a customer
    @Test
    void shouldRetrieveCustomerTransfersSuccessfully() throws Exception {

        Customer customer = createTestCustomer();

        createTestTransferForCustomer(customer, "PENDING");
        createTestTransferForCustomer(customer, "PAID");

        mockMvc.perform(get("/customers/" + customer.getId() + "/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }


    // Test filtering customer transfers by status
    @Test
    void shouldFilterCustomerTransfersByStatus() throws Exception {

        Customer customer = createTestCustomer();

        createTestTransferForCustomer(customer, "PENDING");
        createTestTransferForCustomer(customer, "PAID");

        mockMvc.perform(get("/customers/" + customer.getId() + "/transfers")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }


    // Test that customer transfers are returned newest first
    @Test
    void shouldReturnCustomerTransfersNewestFirst() throws Exception {

        Customer customer = createTestCustomer();

        Transfer firstTransfer =
                createTestTransferForCustomer(customer, "PENDING");

        Transfer secondTransfer =
                createTestTransferForCustomer(customer, "PAID");

        mockMvc.perform(get("/customers/" + customer.getId() + "/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(secondTransfer.getId()))
                .andExpect(jsonPath("$[1].id").value(firstTransfer.getId()));
    }


    // Helper method to create a test customer
    private Customer createTestCustomer() {

        String suffix = uniqueSuffix();

        Customer customer = new Customer();

        customer.setFirstName("Test");
        customer.setLastName("Customer");
        customer.setEmail("customer" + suffix + "@example.com");
        customer.setPhoneNumber("077" + suffix);
        customer.setNationalIdNumber("TEST-C-" + suffix);
        customer.setPhysicalAddress("Test Address, Harare");

        // Placeholder hash for database tests only
        customer.setPinHash("test-pin-hash");

        return customerRepository.save(customer);
    }


    // Helper method to create a test recipient
    private Recipient createTestRecipient(Customer customer) {

        String suffix = uniqueSuffix();

        Recipient recipient = new Recipient();

        recipient.setCustomerId(customer.getId());
        recipient.setFirstName("Test");
        recipient.setLastName("Recipient");
        recipient.setPhoneNumber("078" + suffix);
        recipient.setNationalIdNumber("TEST-R-" + suffix);

        return recipientRepository.save(recipient);
    }


    // Helper method to create a test transfer
    private Transfer createTestTransfer(String status) {

        Customer customer = createTestCustomer();

        return createTestTransferForCustomer(customer, status);
    }


    // Helper method to create a transfer for a specific customer
    private Transfer createTestTransferForCustomer(
            Customer customer,
            String status
    ) {

        Recipient recipient = createTestRecipient(customer);

        Transfer transfer = new Transfer();

        transfer.setCustomerId(customer.getId());
        transfer.setRecipientId(recipient.getId());

        transfer.setAmount(new BigDecimal("100.00"));
        transfer.setFee(new BigDecimal("3.00"));
        transfer.setAmountTotal(new BigDecimal("103.00"));

        transfer.setStatus(status);

        // PAID transfers must have a confirmation code
        if ("PAID".equals(status)) {
            transfer.setConfirmationCode("T" + uniqueSuffix());
        }

        return transferRepository.save(transfer);
    }


    // Generate unique values for test records
    private String uniqueSuffix() {
        return Long.toString(System.nanoTime(), 36);
    }

}
