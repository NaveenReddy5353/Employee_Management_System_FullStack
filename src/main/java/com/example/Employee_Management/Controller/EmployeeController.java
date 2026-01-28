package com.example.Employee_Management.Controller;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartFile;

import com.example.Employee_Management.Exception.UserAlreadyExistsException;
import com.example.Employee_Management.Model.FormResponseDto;
import com.example.Employee_Management.Model.Holiday;
import com.example.Employee_Management.Model.LoginRequestDto;
import com.example.Employee_Management.Model.PasswordResetOtp;
import com.example.Employee_Management.Model.Task;
import com.example.Employee_Management.Model.UpdatePasswordDto;
import com.example.Employee_Management.Model.UpdateRoleDto;
import com.example.Employee_Management.Model.User;
import com.example.Employee_Management.Model.UserCreateDto;
import com.example.Employee_Management.Repository.EmpRepository;
import com.example.Employee_Management.Repository.PasswordResetOtpRepository;
import com.example.Employee_Management.Service.EmployeeService;
import com.example.Employee_Management.Service.HolidayService;
import com.example.Employee_Management.Service.PayslipService;

import io.jsonwebtoken.io.IOException;
import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/myRole")
@CrossOrigin(origins = "http://localhost:4200")
@RestControllerAdvice
public class EmployeeController {
	@Autowired
	private final EmpRepository empRepository;

	@Autowired
	private final PasswordResetOtpRepository otpRepository;

	@Autowired
	EmployeeService service;

	@Autowired
	private HolidayService holidayService;
	
	@Autowired
	private PayslipService payslipService;

	public EmployeeController(EmpRepository empRepository) {
		this.empRepository = empRepository;
		this.otpRepository = null;
	}

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JavaMailSender mailSender;

	private static final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

	@PostMapping("/createUser")
	public ResponseEntity<User> createUser(@RequestBody UserCreateDto dto) {

	    if (empRepository.existsByEmail(dto.getEmail())) {
	        throw new UserAlreadyExistsException("User already exists with this email");
	    }
	    User u = new User();
	    u.setUsername(dto.getUsername());
	    u.setEmail(dto.getEmail());
	    u.setRole(dto.getRole());
	    String rawPassword = service.generateRandomPassword();
	    String encryptedPassword = passwordEncoder.encode(rawPassword);
	    u.setPassword(encryptedPassword);
	    User saved = empRepository.save(u);
	    service.sendUserCreationMail(
	        saved.getEmail(),
	        saved.getUsername(),
	        saved.getRole(),
	        rawPassword
	    );

	    return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}


	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequestDto dto) {
		String username = dto.getUsername();
		String password = dto.getPassword();
		System.out.println("password from login is .. "+dto.getPassword());
		String role = dto.getRole();
		System.out.println("role " + role);
		if (service.validateUser(username, password, role)) {
			System.out.println("validating user"+dto.getUsername());
			System.out.println("validating role"+dto.getRole());
			return ResponseEntity.ok(Map.of("status", "SUCCESS", "username", dto.getUsername(), "role", dto.getRole()));
		} else {
			return ResponseEntity.status(401).body("Invalid username or password");
		}
	}

	@GetMapping(value = "/getData/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<User> getData(@PathVariable Integer id) {
		Optional<User> user = service.getUserFromDatabase(id);

		return user.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PutMapping("/update/{id}")
	public String updateUser(@RequestBody UserCreateDto dto, @PathVariable Integer id) {
		service.updateUserFromDatabase(id, dto);
		return "User Updated successfully";
	}

	@PatchMapping("/updatePatch/{id}")
	public String updateUserByPatch(@RequestBody UserCreateDto dto, @PathVariable Integer id) {
		service.updateUserFromDatabase(id, dto);
		return "User Updated successfully";
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> deleteUser(@PathVariable Integer id) {
		boolean deleted = service.deteleUserFromDatabase(id);
		if (deleted) {
			return ResponseEntity.ok("User deleted successfully");
		} else {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
		}
	}

	@PatchMapping("/updatePassword/{username}")
	public ResponseEntity<?> updatePassword(@PathVariable String username, @RequestBody UpdatePasswordDto dto) {
		System.out.println("username is . " + username);
		User user = empRepository.findByUsername(username).orElse(null);
		System.out.println("User is there");
		String email = user.getEmail();
		boolean updated = service.updatePassword(username, dto.currentPassword, dto.newPassword);
		if (updated) {
			service.sendPasswordUpdatedMail(email,username);
			return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
		} else {
			return ResponseEntity.status(400).body(Map.of("message", "Current password is wrong"));
		}
	}

	@PostMapping("/uploadProfilePic/{username}")
	public ResponseEntity<?> uploadProfilePic(@PathVariable String username, @RequestParam("file") MultipartFile file) {
		System.out.println("username from profile...." + username);
		String imageUrl = service.saveProfilePicture(username, file);
		System.out.println("imageUrl .." + imageUrl);
		if (imageUrl != null) {
			return ResponseEntity.ok(Map.of("imageUrl", imageUrl));
		} else {
			return ResponseEntity.status(400).body("Failed to upload image");
		}
	}

	@GetMapping("/profilePic/{username}")
	public ResponseEntity<byte[]> getProfilePic(@PathVariable String username) throws IOException, java.io.IOException {
		System.out.println("Logged in user is .." + username);
		User user = empRepository.findByUsername(username).orElse(null);
		if (user == null || user.getProfilePic() == null) {
			System.out.println("user is there in db.. " + user);
			return ResponseEntity.notFound().build();
		}
		String filePath = "E:/Angular/Profile_pics/" + user.getProfilePic();
		System.out.println("filePath .." + filePath);
		File file = new File(filePath);
		byte[] imageBytes = Files.readAllBytes(file.toPath());

		return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(imageBytes);
	}

	@PostMapping("/attendance/{username}")
	public ResponseEntity<?> addAttendance(@PathVariable String username, @RequestBody Map<String, String> body) {
		System.out.println("username from profile...." + username);
		String status = body.get("status");
		System.out.println("Ststus is .. " + body.get("status"));
		String mail = body.get("email");
		System.out.println("mail is.... " + body.get("mail"));
		if (status == null || status.isEmpty()) {
			return ResponseEntity.badRequest().body(Map.of("message", "Attendance status is required"));
		}
		boolean updated = service.saveAttendance(username, status, mail);
		if (updated) {
			return ResponseEntity
					.ok(Map.of("message", "Attendance updated successfully", "username", username, "status", status));
		} else {
			return ResponseEntity.status(404).body(Map.of("message", "User not found"));
		}
	}

	@GetMapping("/getAllUsers")
	public ResponseEntity<Page<User>> getListOfUsers(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		logger.info("Info log message");
		logger.debug("Debug log message");
		logger.error("Error log message");
		Pageable pageable = PageRequest.of(page, size);
		Page<User> users = service.getAllUsers(pageable);
		return ResponseEntity.ok(users);

	}

	@GetMapping("/getUser/{role}")
	public ResponseEntity<List<User>> getData(@PathVariable String role) {
		List<User> user = service.getUsersByRoleFromDatabase(role);
		if (user.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.ok(user);
	}

	@GetMapping("/getUserId/{username}")
	public ResponseEntity<?> getUserIdByUsername(@PathVariable String username) {
		Long id = service.getUserIdByUsername(username);
		if (id == null) {
			return ResponseEntity.status(404).body(Map.of("message", "User not found"));
		}
		return ResponseEntity.ok(Map.of("id", id));
	}

	@PatchMapping("/updateRole/{username}")
	public ResponseEntity<?> updateRole(@PathVariable String username, @RequestBody UpdateRoleDto dto) {
		System.out.println("username is . " + username);
		boolean updated = service.updateRole(username, dto.newRole);
		if (updated) {
			return ResponseEntity.ok(Map.of("message", "Role updated successfully"));
		} else {
			return ResponseEntity.status(400).body(Map.of("message", "Current role is not matching"));
		}
	}

	@GetMapping("/employees/all")
	public ResponseEntity<List<User>> getAllEmployees() {
		List<User> employees = service.getAllEmployees();
		return ResponseEntity.ok(employees);
	}

	@PostMapping("/assignTask/{username}")
	public ResponseEntity<?> assignTask(@PathVariable String username, @RequestBody Task task) {
		Task savedTask = service.assignTaskByUsername(username, task);
		return ResponseEntity.ok(Map.of("message", "Task assigned successfully", "taskId", savedTask.getTaskId()));
	}

	@GetMapping("/tasks/{username}")
	public ResponseEntity<?> getTasksForEmployee(@PathVariable String username) {
		return ResponseEntity
				.ok(Map.of("message", "Tasks fetched successfully", "tasks", service.findByUsername(username)));
	}

	@Transactional
	@PostMapping("/forgot-password/send-otp")
	public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> req) {
		String email = req.get("email");
		System.out.println("email... " + email);
		if (!empRepository.existsByEmail(email)) {
			return ResponseEntity.badRequest().body("Email not registered");
		}
		String otp = String.valueOf(100000 + new Random().nextInt(900000));
		PasswordResetOtp entity = new PasswordResetOtp();
		entity.setEmail(email);
		entity.setOtp(otp);
		entity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
		otpRepository.deleteByEmail(email); // remove old OTP
		otpRepository.save(entity);
		service.sendOtpMail(email, otp);
		String mobile = "6304286336";
		System.out.println("mobile .. " + mobile);
		service.sendOtpSms(mobile, otp);
		return ResponseEntity.ok(Map.of("message", "OTP sent successfully"));

	}

	@PostMapping("/forgot-password/verify-otp")
	public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> req) {
		System.out.println("mail is ... " + req.get("email"));
		System.out.println("otp is .... " + req.get("otp"));
		String email = req.get("email");
		String otp = req.get("otp");
		PasswordResetOtp otpEntity = otpRepository.findByEmailAndOtp(email, otp).orElse(null);
		System.out.println("email with provided is ." + otpEntity);
		if (otpEntity == null || otpEntity.getExpiryTime().isBefore(LocalDateTime.now())) {
			return ResponseEntity.badRequest().body("Invalid or expired OTP");
		}
		return ResponseEntity.ok("OTP verified");
	}

	@Transactional
	@PostMapping("/forgot-password/update-password")
	public ResponseEntity<?> updatePassword(@RequestBody Map<String, String> req) {
		String email = req.get("email");
		String username = req.get("username");
		String newPassword = req.get("newPassword");
		if (email == null || newPassword == null || newPassword.isBlank()) {
			return ResponseEntity.badRequest().body("Invalid request");
		}
		Optional<User> optionalUser = empRepository.findByEmail(email);
		if (optionalUser.isEmpty()) {
			return ResponseEntity.badRequest().body("Email not registered");
		}
		User user = optionalUser.get();
		user.setPassword(passwordEncoder.encode(newPassword));
		empRepository.save(user);
		otpRepository.deleteByEmail(email);
		service.sendPasswordUpdatedMail(email,username);
		return ResponseEntity.ok("Password updated successfully");
	}



	@PostMapping("/api/form-response")
	public ResponseEntity<?> receiveForm(@RequestHeader("X-SECRET") String secret, @RequestBody FormResponseDto dto) {

		System.out.println("Name: " + dto.getName());
		System.out.println("Email: " + dto.getEmail());
		System.out.println("Role: " + dto.getRole());
		System.out.println("Comments: " + dto.getComments());

		return ResponseEntity.ok("Received");
	}

	@GetMapping("/getHolidays")
	public List<Holiday> getHolidays() {
		System.out.println("Loading holidays started...");
		return holidayService.getAllHolidays();
	}

	@PostMapping("/addHoloday")
	public ResponseEntity<Holiday> addHoliday(@RequestBody Holiday holiday) {
		System.out.println("holiday frm front end is ..  " + holiday);
		return ResponseEntity.ok(holidayService.addHoliday(holiday));
	}

	@DeleteMapping("/deleteHoliday/{id}")
	public ResponseEntity<Map<String, String>> deleteHoliday(@PathVariable Long id) {
		holidayService.deleteHoliday(id);
		return ResponseEntity.ok(Map.of("message", "Holiday deleted"));
	}

	@PutMapping("/updateHoliday/{id}")
	public ResponseEntity<?> updateHoliday(@PathVariable Long id, @RequestBody Holiday holiday) {
		System.out.println("id from front end is ..." + id);
		System.out.println("Holiday data is   " + holiday.getHolidayName());
		holidayService.updateHoliday(id, holiday);
		return ResponseEntity.ok("Holiday updated");
	}

	@GetMapping("/download/{type}")
	public ResponseEntity<byte[]> downloadHolidays(@PathVariable String type) throws Exception {

		byte[] fileData;
		String fileName;
		String contentType;
		switch (type.toLowerCase()) {
		case "pdf":
			fileData = holidayService.generatePdf();
			fileName = "Holiday_List.pdf";
			contentType = "application/pdf";
			break;
		case "excel":
			fileData = holidayService.generateExcel();
			fileName = "Holiday_List.xlsx";
			contentType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
			break;
		case "doc":
			fileData = holidayService.generateWord();
			fileName = "Holiday_List.docx";
			contentType = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
			break;
		default:
			return ResponseEntity.badRequest().build();
		}

		return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
				.contentType(MediaType.parseMediaType(contentType)).body(fileData);
	}
	
	@GetMapping("/getPayslip")
	public ResponseEntity<String> sendPayslips() {
		return payslipService.sendMonthlyPayslips();
	}
	
	@GetMapping("/getPayslip/{id}")
	public ResponseEntity<String> sendPayslipToUser(@PathVariable Long id) throws Exception {
		return payslipService.sendMonthlyPayslipsToUser(id);
	}

}
