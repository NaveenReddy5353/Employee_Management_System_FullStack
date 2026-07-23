package com.example.Employee_Management.Service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.Employee_Management.Model.PaymentRequest;
import com.example.Employee_Management.Model.PaymentResponse;
import com.example.Employee_Management.Model.PaymentTransaction;
import com.example.Employee_Management.Repository.PaymentRepository;

@Service
public class PaymentService {
	
	@Autowired
	private PaymentRepository paymentRepository;

	public PaymentResponse processPayment(String idempotencyKey, PaymentRequest paymentRequest) {
		Optional<PaymentTransaction>  existingTransaction = paymentRepository.findByIdempotencyKey(idempotencyKey);
		if(existingTransaction.isPresent()) {
			System.out.println("transaction key is existed");
			PaymentTransaction tx = existingTransaction.get();
			System.out.println("old is   ,,, "+tx);
			return new PaymentResponse(tx.getTransactionReference(), tx.getStatus(), tx.getAmount());
			
		}
		String transactionRef = UUID.randomUUID().toString();
		PaymentTransaction payment =  new PaymentTransaction();
		payment.setTransactionReference(transactionRef);
		payment.setAccountNumber(paymentRequest.getAccountNumber());
		payment.setAmount(paymentRequest.getAmount());
		payment.setIdempotencyKey(idempotencyKey);
		payment.setStatus("SUCCESS");
		
		paymentRepository.save(payment);
		return new PaymentResponse(transactionRef, "SUCCESS",paymentRequest.getAmount());
	}


}
