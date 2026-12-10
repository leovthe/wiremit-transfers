package com.wiremit.wiremit_transfers.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "recipients")
public class Recipient {
    // Unique recipient identifier
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID of the customer who saved this recipient
    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    // Recipient first name
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    // Recipient last name
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    // Recipient phone number
    @Column(name = "phone_number", nullable = false, length = 30)
    private String phoneNumber;

    // Recipient national identification number
    // Used to verify identity during withdrawal
    @Column(name = "national_id_number", nullable = false, length = 50)
    private String nationalIdNumber;

    // Record when the recipient was added
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;


    // Default constructor required by JPA
    public Recipient() {
    }


    // Getters

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getNationalIdNumber() {
        return nationalIdNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    // Setters

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setNationalIdNumber(String nationalIdNumber) {
        this.nationalIdNumber = nationalIdNumber;
    }

}
