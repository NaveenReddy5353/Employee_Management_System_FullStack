package com.example.Employee_Management.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "payment_transaction",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "idempotency_key")
    }
)
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String idempotencyKey;

    private String accountNumber;

    private Double amount;

    private String status;

    private String transactionReference;

	public Long getId() {
		return id;
	}

	public String getIdempotencyKey() {
		return idempotencyKey;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public Double getAmount() {
		return amount;
	}

	public String getStatus() {
		return status;
	}

	public String getTransactionReference() {
		return transactionReference;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setIdempotencyKey(String idempotencyKey) {
		this.idempotencyKey = idempotencyKey;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setTransactionReference(String transactionReference) {
		this.transactionReference = transactionReference;
	}

	public PaymentTransaction(Long id, String idempotencyKey, String accountNumber, Double amount, String status,
			String transactionReference) {
		super();
		this.id = id;
		this.idempotencyKey = idempotencyKey;
		this.accountNumber = accountNumber;
		this.amount = amount;
		this.status = status;
		this.transactionReference = transactionReference;
	}

	public PaymentTransaction() {
	}

	@Override
	public String toString() {
		return "PaymentTransaction [id=" + id + ", idempotencyKey=" + idempotencyKey + ", accountNumber="
				+ accountNumber + ", amount=" + amount + ", status=" + status + ", transactionReference="
				+ transactionReference + ", getId()=" + getId() + ", getIdempotencyKey()=" + getIdempotencyKey()
				+ ", getAccountNumber()=" + getAccountNumber() + ", getAmount()=" + getAmount() + ", getStatus()="
				+ getStatus() + ", getTransactionReference()=" + getTransactionReference() + ", getClass()="
				+ getClass() + ", hashCode()=" + hashCode() + ", toString()=" + super.toString() + "]";
	}

    // getters setters
}