package com.example.Employee_Management.Model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "PASSWORD_RESET_OTP")
public class PasswordResetOtp {
	
	 @Id
	    @Column(name = "EMAIL")
	    private String email;

	    @Column(name = "OTP")
	    private String otp;

	    @Column(name = "EXPIRY_TIME")
	    private LocalDateTime expiryTime;

		public PasswordResetOtp(String email, String otp, LocalDateTime expiryTime) {
			super();
			this.email = email;
			this.otp = otp;
			this.expiryTime = expiryTime;
		}

		public PasswordResetOtp() {
			// TODO Auto-generated constructor stub
		}

		@Override
		public String toString() {
			return "PasswordResetOtp [email=" + email + ", otp=" + otp + ", expiryTime=" + expiryTime + ", getEmail()="
					+ getEmail() + ", getOtp()=" + getOtp() + ", getExpiryTime()=" + getExpiryTime() + ", getClass()="
					+ getClass() + ", hashCode()=" + hashCode() + ", toString()=" + super.toString() + "]";
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public String getOtp() {
			return otp;
		}

		public void setOtp(String otp) {
			this.otp = otp;
		}

		public LocalDateTime getExpiryTime() {
			return expiryTime;
		}

		public void setExpiryTime(LocalDateTime expiryTime) {
			this.expiryTime = expiryTime;
		}

}
