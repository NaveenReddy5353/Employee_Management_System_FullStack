package com.example.Employee_Management.Model;

public class PaymentRequest {

    private String accountNumber;

    private Double amount;

	public String getAccountNumber() {
		return accountNumber;
	}

	public Double getAmount() {
		return amount;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}

	public PaymentRequest(String accountNumber, Double amount) {
		super();
		this.accountNumber = accountNumber;
		this.amount = amount;
	}

	@Override
	public String toString() {
		return "PaymentRequest [accountNumber=" + accountNumber + ", amount=" + amount + "]";
	}

    // getters setters
}