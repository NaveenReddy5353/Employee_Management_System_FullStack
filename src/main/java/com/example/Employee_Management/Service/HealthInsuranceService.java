package com.example.Employee_Management.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Employee_Management.Model.HealthInsurance;
import com.example.Employee_Management.Model.HealthInsuranceDto;
import com.example.Employee_Management.Model.User;
import com.example.Employee_Management.Repository.EmpRepository;
import com.example.Employee_Management.Repository.HealthInsuranceRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Transactional
@Service
public class HealthInsuranceService {

	private static final String HID_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
	private static final int HID_RANDOM_LENGTH = 6;
	private static final int HID_MAX_ATTEMPTS = 10;

	private final SecureRandom secureRandom = new SecureRandom();

	@Autowired
	private HealthInsuranceRepository insuranceRepository;

	@Autowired
	private EmpRepository empRepository;

	@Autowired
	private MailService mailService;

	/**
	 * Create a new health insurance record for an existing employee. Sends a
	 * confirmation mail using the existing SMTP-backed MailService.
	 */
	public HealthInsurance createInsurance(HealthInsuranceDto dto) {
		log.info("Creating health insurance for email={}", dto.getEmail());

		if (dto.getEmail() == null || dto.getEmail().isBlank()) {
			throw new IllegalArgumentException("Employee email is required");
		}

		Optional<User> userOpt = empRepository.findByEmail(dto.getEmail());
		if (userOpt.isEmpty()) {
			log.warn("No employee found for email={}", dto.getEmail());
			throw new IllegalArgumentException("No employee found with email: " + dto.getEmail());
		}

		if (insuranceRepository.existsByEmail(dto.getEmail())) {
			log.warn("Insurance already exists for email={}", dto.getEmail());
			throw new IllegalStateException("Health insurance already exists for this employee");
		}

		HealthInsurance insurance = new HealthInsurance();
		insurance.setHealthId(generateUniqueHealthId());
		insurance.setName(dto.getName());
		insurance.setAge(dto.getAge());
		insurance.setGender(dto.getGender());
		insurance.setEmail(dto.getEmail());
		insurance.setNomineeName(dto.getNomineeName());
		insurance.setNomineeRelationship(dto.getNomineeRelationship());
		insurance.setNomineeContact(dto.getNomineeContact());

		HealthInsurance saved = insuranceRepository.save(insurance);
		log.info("Health insurance created healthId={} for email={}", saved.getHealthId(), saved.getEmail());

		sendInsuranceCreationMail(saved);
		return saved;
	}

	public Optional<HealthInsurance> getByHealthId(String healthId) {
		return insuranceRepository.findByHealthId(healthId);
	}

	public Optional<HealthInsurance> getByEmail(String email) {
		return insuranceRepository.findByEmail(email);
	}

	public List<HealthInsurance> getAll() {
		return insuranceRepository.findAll();
	}

	/**
	 * Update mutable details of an insurance record identified by healthId. The
	 * healthId itself is immutable.
	 */
	public HealthInsurance updateInsurance(String healthId, HealthInsuranceDto dto) {
		log.info("Updating health insurance healthId={}", healthId);
		HealthInsurance insurance = insuranceRepository.findByHealthId(healthId)
				.orElseThrow(() -> new IllegalArgumentException("No insurance found for healthId: " + healthId));

		if (dto.getName() != null) {
			insurance.setName(dto.getName());
		}
		if (dto.getAge() != null) {
			insurance.setAge(dto.getAge());
		}
		if (dto.getGender() != null) {
			insurance.setGender(dto.getGender());
		}
		if (dto.getNomineeName() != null) {
			insurance.setNomineeName(dto.getNomineeName());
		}
		if (dto.getNomineeRelationship() != null) {
			insurance.setNomineeRelationship(dto.getNomineeRelationship());
		}
		if (dto.getNomineeContact() != null) {
			insurance.setNomineeContact(dto.getNomineeContact());
		}
		// email is intentionally NOT updatable here — it links the policy to the
		// employee.

		insurance.setUpdatedAt(LocalDateTime.now());
		return insuranceRepository.save(insurance);
	}

	public boolean deleteByHealthId(String healthId) {
		log.info("Deleting health insurance healthId={}", healthId);
		Optional<HealthInsurance> opt = insuranceRepository.findByHealthId(healthId);
		if (opt.isEmpty()) {
			return false;
		}
		insuranceRepository.delete(opt.get());
		return true;
	}

	/**
	 * Build a HID like HID-2026-A1B2C3 and retry until we find one not in the DB.
	 */
	private String generateUniqueHealthId() {
		String year = String.valueOf(Year.now().getValue());
		for (int attempt = 0; attempt < HID_MAX_ATTEMPTS; attempt++) {
			StringBuilder sb = new StringBuilder(HID_RANDOM_LENGTH);
			for (int i = 0; i < HID_RANDOM_LENGTH; i++) {
				sb.append(HID_CHARS.charAt(secureRandom.nextInt(HID_CHARS.length())));
			}
			String candidate = "HID-" + year + "-" + sb.toString();
			if (!insuranceRepository.existsByHealthId(candidate)) {
				return candidate;
			}
			log.warn("HealthId collision on attempt={} candidate={}", attempt + 1, candidate);
		}
		throw new IllegalStateException("Unable to generate a unique HealthId after " + HID_MAX_ATTEMPTS + " attempts");
	}

	private void sendInsuranceCreationMail(HealthInsurance insurance) {
		try {
			mailService.sendMail(insurance.getEmail(), "Your Health Insurance has been created",
					"health-insurance-created-email.txt",
					Map.of("NAME", safe(insurance.getName()), "HEALTH_ID", safe(insurance.getHealthId()), "AGE",
							insurance.getAge() == null ? "" : String.valueOf(insurance.getAge()), "GENDER",
							safe(insurance.getGender()), "NOMINEE_NAME", safe(insurance.getNomineeName()),
							"NOMINEE_RELATIONSHIP", safe(insurance.getNomineeRelationship()), "NOMINEE_CONTACT",
							safe(insurance.getNomineeContact())));
		} catch (Exception e) {
			// Mail failure should not roll back the insurance creation; just log it.
			log.error("Insurance created but mail dispatch failed for healthId={}", insurance.getHealthId(), e);
		}
	}

	private String safe(String v) {
		return v == null ? "" : v;
	}
}
