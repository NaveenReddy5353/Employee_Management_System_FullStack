package com.example.Employee_Management.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.Employee_Management.Model.PaymentTransaction;

public interface PaymentRepository extends JpaRepository<PaymentTransaction, Long>{

	Optional<PaymentTransaction> findByIdempotencyKey(String idempotencyKey);

}
