package com.example.Employee_Management.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Employee_Management.Model.PasswordResetOtp;
@Repository
public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, String> {

Optional<PasswordResetOtp> findByEmailAndOtp(String email, String otp);
void deleteByEmail(String email);
}
