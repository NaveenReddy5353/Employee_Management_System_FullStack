package com.example.Employee_Management.Model;

public class PaymentResponse {

    public PaymentResponse() {
		super();
	}

	private String transactionReference;

    private String status;

    private Double amount;

    public PaymentResponse(
            String transactionReference,
            String status,
            Double amount) {

        this.transactionReference = transactionReference;
        this.status = status;
        this.amount = amount;
    }

	public String getTransactionReference() {
		return transactionReference;
	}

	public String getStatus() {
		return status;
	}

	public Double getAmount() {
		return amount;
	}

	public void setTransactionReference(String transactionReference) {
		this.transactionReference = transactionReference;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setAmount(Double amount) {
		this.amount = amount;
	}
}
