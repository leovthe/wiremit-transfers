package com.wiremit.wiremit_transfers.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name= "customers")

public class Customer {
    // Unique customer identifier
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Customer first name
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    // Customer last name
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    // Customer email address
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // Customer phone number
    @Column(name = "phone_number", nullable = false, unique = true, length = 30)
    private String phoneNumber;

    // Customer national identification number
    @Column(name = "national_id_number", nullable = false, unique = true, length = 50)
    private String nationalIdNumber;

    // Customer physical residential address
    @Column(name = "physical_address", nullable = false, columnDefinition = "TEXT")
    private String physicalAddress;

    // Securely stored hashed customer PIN
    @Column(name = "pin_hash", nullable = false, length = 255)
    private String pinHash;

    // Account creation timestamp managed by the database
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;


    // Default constructor required by JPA
    public Customer() {
    }


    // Getters

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getNationalIdNumber() {
        return nationalIdNumber;
    }

    public String getPhysicalAddress() {
        return physicalAddress;
    }

    public String getPinHash() {
        return pinHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    // Setters

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setNationalIdNumber(String nationalIdNumber) {
        this.nationalIdNumber = nationalIdNumber;
    }

    public void setPhysicalAddress(String physicalAddress) {
        this.physicalAddress = physicalAddress;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }
}
