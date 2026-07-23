package com.example.Employee_Management.Service;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.Employee_Management.Model.Task;
import com.example.Employee_Management.Model.User;
import com.example.Employee_Management.Model.UserAttendance;
import com.example.Employee_Management.Model.UserAttendanceDTO;
import com.example.Employee_Management.Model.UserCreateDto;
import com.example.Employee_Management.Repository.EmpRepository;
import com.example.Employee_Management.Repository.TaskRepository;
import com.example.Employee_Management.Repository.UserAttendanceRepository;
import com.example.Employee_Management.Repository.UserRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Transactional
@Service
public class EmployeeService {

	@Autowired
	private EmpRepository empRepository;
	@Autowired
	private UserAttendanceRepository attendanceRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private TaskRepository taskRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JavaMailSender mailSender;

	@Autowired
	MailService mailService;

	@Value("${apikey}")
	private String apikey;

	@Value("${googleFormLink}")
	private String googleFormLink;

	@Value("${smsUrl}")
	private String smsUrl;

	@Value("${chars}")
	private String chars;

	public Optional<User> getUserFromDatabase(Integer id) {
		return empRepository.findById(id);
	}

	public Optional<User> updateUserFromDatabase(Integer id, UserCreateDto dto) {
		Optional<User> userOpt = empRepository.findById(id);
		if (userOpt.isPresent()) {
			User user = userOpt.get();
			user.setUsername(dto.getUsername());
			user.setPassword(dto.getPassword());
			user.setRole(dto.getRole());
			User updatedUser = empRepository.save(user);
			return Optional.of(updatedUser);
		}
		return Optional.empty();

	}

	public boolean deteleUserFromDatabase(Integer id) {
		if (empRepository.existsById(id)) {
			empRepository.deleteById(id);
			return true;
		} else {
			return false;
		}

	}

	public boolean validateUser(String username, String rawPassword, String role) {
		log.debug("Validating user credentials for username={}", username);
		Optional<User> optionalUser = userRepository.findByUsername(username);
		if (optionalUser.isEmpty()) {
			log.warn("User not found in DB during validation: username={}", username);
			return false;
		}
		User user = optionalUser.get();
		if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
			log.warn("Password mismatch for username={}", username);
			return false;
		}
		return user.getRole() != null && role != null && user.getRole().equalsIgnoreCase(role);
	}

	public boolean updatePassword(String username, String currentPassword, String newPassword) {
		Optional<User> userOptional = empRepository.findByUsername(username);
		if (!userOptional.isPresent()) {
			return false;
		}
		User user = userOptional.get();
		if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
			return false;
		}
		String encryptedNewPassword = passwordEncoder.encode(newPassword);
		user.setPassword(encryptedNewPassword);
		empRepository.save(user);
		return true;
	}

	public String saveProfilePicture(String username, MultipartFile file) {
		try {
			Optional<User> userOptional = empRepository.findByUsername(username);
			if (!userOptional.isPresent()) {
				log.warn("User not found while saving profile picture: username={}", username);
				return null;
			}
			User user = userOptional.get();
			String folder = "E:\\Angular\\Profile_pics\\";
			Files.createDirectories(Paths.get(folder));
			String filename = username + "_" + file.getOriginalFilename();
			Path path = Paths.get(folder + filename);
			Files.write(path, file.getBytes());
			user.setProfilePic(filename);
			empRepository.save(user);
			log.info("Profile picture saved successfully for username={}", username);
			return "http://localhost:8080/images/" + filename;
		} catch (Exception e) {
			log.error("Error while saving profile picture for username={}", username, e);
			return null;
		}
	}

	public boolean saveAttendance(String username, String status, String mail) {
		Optional<User> userOptional = empRepository.findByUsername(username);
		if (!userOptional.isPresent()) {
			log.warn("User not found while saving attendance: username={}", username);
			return false;
		}
		User user = userOptional.get();
		UserAttendance attendance = new UserAttendance();
		attendance.setUser(user);
		attendance.setUsername(user.getUsername());
		attendance.setAttendanceStatus(status);
		attendance.setAttendanceDate(LocalDate.now());
		attendanceRepository.save(attendance);
		return true;
	}

	public List<User> getUsersByRoleFromDatabase(String role) {
		return empRepository.findByRole(role);
	}

	public Page<User> getAllUsers(Pageable pageable) {
		return empRepository.findAll(pageable);

	}

	public Long getUserIdByUsername(String username) {
		return empRepository.findIdByUsername(username);
	}

	public boolean updateRole(String username, String newRole) {
		User user = empRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
		user.setRole(newRole);
		empRepository.save(user);
		return true;
	}

	public List<User> getAllEmployees() {
		return empRepository.findAll();
	}

	public Task assignTaskByUsername(String username, Task task) {
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
		task.setUser(user);
		return taskRepository.save(task);
	}

	public List<Task> findByUsername(String username) {
		User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
		int userId = user.getId();
		return taskRepository.findByUserId(userId);
	}

	public void sendUserCreationMail(String email, String username, String role, String password) {
		mailService.sendMail(email, "Account Creation In Finstack Solutions", "user-creation-email.txt",
				Map.of("USERNAME", username, "ROLE", role, "PASSWORD", password));
	}

	public void sendOtpMail(String email, String otp) {
		mailService.sendMail(email, "OTP for Password Reset", "otp-email.txt",
				Map.of("OTP", otp, "FORM_LINK", googleFormLink));
		System.out.println("registry link is....." + googleFormLink);
	}

	public void sendPasswordUpdatedMail(String email, String username) {
		mailService.sendMail(email, "Password Update Confirmation", "password-updated-email.txt",
				Map.of("USERNAME", username));
	}

	public void sendOtpSms(String mobile, String otp) {
		try {
			URL smsUrl = new URL("https://www.fast2sms.com/dev/bulkV2");
			HttpURLConnection conn = (HttpURLConnection) smsUrl.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("authorization", apikey);
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setRequestProperty("Accept", "application/json");
			conn.setDoOutput(true);
			String payload = """
					{
					  "route":"q",
					  "message":"Your OTP is %s. Valid for 5 minutes.",
					  "numbers":"%s"
					}
					""".formatted(otp, mobile);
			try (OutputStream os = conn.getOutputStream()) {
				os.write(payload.getBytes(StandardCharsets.UTF_8));
			}
			int responseCode = conn.getResponseCode();
			if (responseCode == 200) {
				log.info("OTP SMS sent to mobile={}", mobile);
			} else {
				try (var err = conn.getErrorStream()) {
					if (err != null) {
						log.error("OTP SMS failed. Response={}", new String(err.readAllBytes()));
					}
				}
			}
		} catch (Exception e) {
			log.error("Exception while sending OTP SMS to mobile={}", mobile, e);
		}
	}

	public String generateRandomPassword() {
		SecureRandom random = new SecureRandom();
		StringBuilder password = new StringBuilder();
		for (int i = 0; i < 8; i++) {
			password.append(chars.charAt(random.nextInt(chars.length())));
		}
		return password.toString();
	}

	public String getUserRoleFromDatabase(String username) {
		return empRepository.findByUsername(username).map(User::getRole)
				.orElseThrow(() -> new RuntimeException("User not found"));
	}

	public List<UserAttendanceDTO> getAttendanceByUserId(Long userId) {
		List<UserAttendance> list = attendanceRepository.findByUser_Id(userId);
		return list.stream().map(att -> {
			UserAttendanceDTO dto = new UserAttendanceDTO();
			dto.setAttendanceId(att.getAttendanceId());
			dto.setUsername(att.getUsername());
			dto.setAttendanceStatus(att.getAttendanceStatus());
			dto.setAttendanceDate(att.getAttendanceDate());
			return dto;
		}).toList();
	}

	public List<Task> getAllTasks() {
		return taskRepository.findAll();
	}

}
