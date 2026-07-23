package com.example.Employee_Management.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Employee_Management.Model.HealthInsurance;

@Repository
public interface HealthInsuranceRepository extends JpaRepository<HealthInsurance, Long> {

	Optional<HealthInsurance> findByHealthId(String healthId);

	Optional<HealthInsurance> findByEmail(String email);

	List<HealthInsurance> findAllByEmail(String email);

	boolean existsByHealthId(String healthId);

	boolean existsByEmail(String email);

	void deleteByHealthId(String healthId);
}
