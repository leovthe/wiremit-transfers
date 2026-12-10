package com.wiremit.wiremit_transfers.repository;

import com.wiremit.wiremit_transfers.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

}
