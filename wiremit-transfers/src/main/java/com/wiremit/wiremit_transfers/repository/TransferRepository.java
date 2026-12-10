package com.wiremit.wiremit_transfers.repository;

import com.wiremit.wiremit_transfers.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer,Long> {

    List<Transfer> findByCustomerIdOrderByCreatedAtDescIdDesc(Long customerId);

    List<Transfer> findByCustomerIdAndStatusOrderByCreatedAtDescIdDesc(
            Long customerId, String status
    );
}
