package com.example.Employee_Management.Controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Employee_Management.Model.HealthInsurance;
import com.example.Employee_Management.Model.HealthInsuranceDto;
import com.example.Employee_Management.Service.HealthInsuranceService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/health-insurance")
@CrossOrigin(origins = "http://localhost:4200")
public class HealthInsuranceController { 

	@Autowired
	private HealthInsuranceService insuranceService;

	@PostMapping("/create")
	public ResponseEntity<?> create(@RequestBody HealthInsuranceDto dto) {
		log.info("Create health insurance request for email={}", dto.getEmail());
		try {
			HealthInsurance saved = insuranceService.createInsurance(dto);
			return ResponseEntity.status(HttpStatus.CREATED).body(saved);
		} catch (IllegalArgumentException e) {
			log.warn("Bad request creating insurance: {}", e.getMessage());
			return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
		} catch (IllegalStateException e) {
			log.warn("Conflict creating insurance: {}", e.getMessage());
			return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
		}
	}

	@GetMapping("/{healthId}")
	public ResponseEntity<?> getByHealthId(@PathVariable String healthId) {
		Optional<HealthInsurance> opt = insuranceService.getByHealthId(healthId);
		return opt.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("message", "No insurance found for healthId: " + healthId)));
	}

	@GetMapping("/by-email/{email}")
	public ResponseEntity<?> getByEmail(@PathVariable String email) {
		Optional<HealthInsurance> opt = insuranceService.getByEmail(email);
		return opt.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("message", "No insurance found for email: " + email)));
	}

	@GetMapping("/all")
	public ResponseEntity<List<HealthInsurance>> getAll() {
		return ResponseEntity.ok(insuranceService.getAll());
	}

	@PutMapping("/update/{healthId}")
	public ResponseEntity<?> update(@PathVariable String healthId, @RequestBody HealthInsuranceDto dto) {
		try {
			HealthInsurance updated = insuranceService.updateInsurance(healthId, dto);
			return ResponseEntity.ok(updated);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
		}
	}

	@PatchMapping("/update/{healthId}")
	public ResponseEntity<?> patch(@PathVariable String healthId, @RequestBody HealthInsuranceDto dto) {
		try {
			HealthInsurance updated = insuranceService.updateInsurance(healthId, dto);
			return ResponseEntity.ok(updated);
		} catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", e.getMessage()));
		}
	}

	@DeleteMapping("/delete/{healthId}")
	public ResponseEntity<?> delete(@PathVariable String healthId) {
		boolean deleted = insuranceService.deleteByHealthId(healthId);
		if (deleted) {
			return ResponseEntity.ok(Map.of("message", "Health insurance deleted successfully"));
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(Map.of("message", "No insurance found for healthId: " + healthId));
	}
}
