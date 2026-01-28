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
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
/*import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;*/
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.Employee_Management.Model.Task;
import com.example.Employee_Management.Model.User;
import com.example.Employee_Management.Model.UserAttendance;
import com.example.Employee_Management.Model.UserCreateDto;
import com.example.Employee_Management.Repository.EmpRepository;
import com.example.Employee_Management.Repository.TaskRepository;
import com.example.Employee_Management.Repository.UserAttendanceRepository;
import com.example.Employee_Management.Repository.UserRepository;

/*import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;*/
@Transactional
@Service
public class EmployeeService {
	@Autowired
	private EmpRepository empRepository;
	/*
	 * @Autowired private JavaMailSender mailSender;
	 */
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
		System.out.println("iddddd ..... " + id);
		if (empRepository.existsById(id)) {
			empRepository.deleteById(id);
			return true;
		} else {
			return false;
		}

	}

	/*
	 * public boolean validateUser(String username, String rawPassword, String role)
	 * { Optional<User> optionalUser = userRepository.findByUsername(username);
	 * 
	 * if (optionalUser.isEmpty()) { return false; }
	 * 
	 * User user = optionalUser.get();
	 * System.out.println("user enetered password is... " + rawPassword);
	 * System.out.println("database stored hased password is.... " +
	 * user.getPassword()); return passwordEncoder.matches(rawPassword,
	 * user.getPassword()); }
	 */

	/*
	 * public boolean validateUser(String username, String rawPassword, String role)
	 * {
	 * 
	 * Optional<User> optionalUser = userRepository.findByUsername(username); if
	 * (optionalUser.isEmpty()) { return false; } User user = optionalUser.get(); //
	 * 🔐 Validate password if (!passwordEncoder.matches(rawPassword,
	 * user.getPassword())) { return false; } // 🎭 Validate role (case-insensitive)
	 * return user.getRole().equalsIgnoreCase(role); }
	 */

	public boolean validateUser(String username, String rawPassword, String role) {
		Optional<User> optionalUser = userRepository.findByUsername(username);
		if (optionalUser.isEmpty()) {
			System.out.println("user is empty..");
			return false;
		}
		System.out.println("user is there");
		User user = optionalUser.get();
		// 🔐 Password validation
		System.out.println("raw password  " + rawPassword);
		System.out.println("old password id " + user.getPassword());
		if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
			System.out.println("password mismatch");
			return false;
		}
		System.out.println("password matched");
		return user.getRole() != null && role != null && user.getRole().equalsIgnoreCase(role);
	}

	public boolean updatePassword(String username, String currentPassword, String newPassword) {
		Optional<User> userOptional = empRepository.findByUsername(username);
		if (!userOptional.isPresent()) {
			System.out.println("user is not there..");
			return false;
		}
		System.out.println("user is there in database");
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
			System.out.println("user......" + username);
			System.out.println("file ...." + file);
			Optional<User> userOptional = empRepository.findByUsername(username);
			if (!userOptional.isPresent()) {
				System.out.println("user is not there");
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
			return "http://localhost:8080/images/" + filename;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public boolean saveAttendance(String username, String status, String mail) {
		Optional<User> userOptional = empRepository.findByUsername(username);
		if (!userOptional.isPresent()) {
			System.out.println("user is not there");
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
		System.out.println("username is .. " + username);
		System.out.println("role is .. " + newRole);
		Optional<User> userOptional = empRepository.findByUsername(username);
		System.out.println(userOptional);
		if (!userOptional.isPresent()) {
			System.out.println("user is not there..");
			return false;
		}
		User user = userOptional.get();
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

	public void sendUserCreationMail(String toEmail, String username, String role, String password) {

		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(toEmail);
		message.setSubject("Account Creation In Finstack Solutions");

		message.setText("Hello " + username + ",\n\n"
				+ "Your account has been created successfully in FInstack Solutions Organisation.\n\n" + "Role: " + role
				+ "\n" + "Temporary Password: " + password + "\n\n"
				+ "You can login with the provided and can change your password.\n\n" + "Regards,\nAdmin Team");

		mailSender.send(message);
	}

	public void sendOtpMail(String toEmail, String otp) {
		SimpleMailMessage message = new SimpleMailMessage();

		String googleFormLink = "https://docs.google.com/forms/d/e/1FAIpQLSes-bC3A2HRSVzd1Km3SMh1sQMYqZB9iGxjgbuc9EDc1RpyuQ/viewform?usp=dialog";
		// String
		// googleFormLink="https://finstacksolutions-my.sharepoint.com/:u:/g/personal/venugopal_kambam_finstack-tech_com/IQAyuWfrKHJvRaOurTJoQUORAZMn_-ynkUTAEkP42151bb8?e=Cf2vWO";
		System.out.println(googleFormLink);
		String body = """
				Dear User,
				Your OTP for password reset is: %s
				This OTP is valid for 5 minutes.
				Please also fill the following Google Form if required:
				%s
				If you did not request this, please ignore this email.
				Regards,
				Employee Management System
				""".formatted(otp, googleFormLink);
		message.setTo(toEmail);
		message.setSubject("Password Reset OTP");
		message.setText(body);
		mailSender.send(message);
	}

	public void sendOtpSms(String mobile, String otp) {
		try {
			String apiKey = "0eI4zfDNtpPEaYOG5wcCA2WKLhorQyVl18bxJXSuHZq3RUv9gMRANFg4G3J6Z1wQKWheUdD5u7TnijVc";
			URL url = new URL("https://www.fast2sms.com/dev/bulkV2");
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("authorization", apiKey);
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
			System.out.println("Fast2SMS response code: " + responseCode);
			if (responseCode == 200) {
				System.out.println("OTP SMS sent to " + mobile);
			} else {
				// 🔍 READ ERROR RESPONSE (IMPORTANT)
				try (var err = conn.getErrorStream()) {
					if (err != null) {
						System.out.println(new String(err.readAllBytes()));
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String generateRandomPassword() {
		String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789@#$%&*";
		SecureRandom random = new SecureRandom();
		StringBuilder password = new StringBuilder();

		for (int i = 0; i < 8; i++) {
			password.append(chars.charAt(random.nextInt(chars.length())));
		}
		return password.toString();
	}

	public void sendPasswordUpdatedMail(String email, String username) {
		SimpleMailMessage message = new SimpleMailMessage();
		message.setTo(email);
		message.setSubject("Password Update Confirmation");

		message.setText("Hello " + username + ",\n\n"
				+ "This is to inform you that your account password has been updated successfully.\n\n"
				+ "If you did not initiate this change, please contact the support team immediately.\n\n"
				+ "For security reasons, please do not share your password with anyone.\n\n" + "Regards,\n"
				+ "Admin Team");

		mailSender.send(message);

	}

}
