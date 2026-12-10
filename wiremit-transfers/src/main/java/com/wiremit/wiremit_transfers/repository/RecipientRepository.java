package com.wiremit.wiremit_transfers.repository;

import com.wiremit.wiremit_transfers.entity.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipientRepository extends JpaRepository<Recipient,Long> {

    boolean existsByIdAndCustomerId(Long id, Long customerId);
}
