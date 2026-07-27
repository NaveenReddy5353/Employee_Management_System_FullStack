package com.example.Employee_Management.Controller;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import com.example.Employee_Management.Exception.VerifiedException;
import com.example.Employee_Management.Model.ChatRequest;
import com.example.Employee_Management.Model.FormResponseDto;
import com.example.Employee_Management.Model.Holiday;
import com.example.Employee_Management.Model.LaptopData;
import com.example.Employee_Management.Model.LoginRequestDto;
import com.example.Employee_Management.Model.PasswordResetOtp;
import com.example.Employee_Management.Model.PaymentRequest;
import com.example.Employee_Management.Model.PaymentResponse;
import com.example.Employee_Management.Model.Task;
import com.example.Employee_Management.Model.UpdatePasswordDto;
import com.example.Employee_Management.Model.UpdateRoleDto;
import com.example.Employee_Management.Model.User;
import com.example.Employee_Management.Model.UserAttendanceDTO;
import com.example.Employee_Management.Model.UserCreateDto;
import com.example.Employee_Management.Repository.EmpRepository;
import com.example.Employee_Management.Repository.LaptopDataRepository;
import com.example.Employee_Management.Repository.PasswordResetOtpRepository;
import com.example.Employee_Management.Service.EmployeeService;
import com.example.Employee_Management.Service.HolidayService;
import com.example.Employee_Management.Service.LLMService;
import com.example.Employee_Management.Service.PaymentService;
import com.example.Employee_Management.Service.PayslipService;
import com.example.Employee_Management.Util.JwtUtil;

import io.jsonwebtoken.io.IOException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping({ "/myRole", "/export-lc" })
@CrossOrigin(origins = "http://localhost:4200")
@RestControllerAdvice
public class EmployeeController { 
	@Autowired
	private final EmpRepository empRepository;

	@Autowired
	private final LaptopDataRepository laptopRepo;

	@Autowired
	private final PasswordResetOtpRepository otpRepository;

	@Autowired
	EmployeeService service;

	@Autowired
	private HolidayService holidayService;

	@Autowired
	private PayslipService payslipService;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private LLMService llmService;

	@Autowired
	private PaymentService paymentService;

	@Value("${mobileNum}")
	private String mobileNum;

	public EmployeeController(EmpRepository empRepository, LaptopDataRepository laptopRepo, LLMService llmService) {
		this.empRepository = empRepository;
		this.laptopRepo = laptopRepo;
		this.otpRepository = null;
		this.llmService = llmService;
	}

	@Autowired
	private PasswordEncoder passwordEncoder;

	@PostMapping("/createUser")
	public ResponseEntity<User> createUser(@RequestBody UserCreateDto dto) {
		log.info("Creating new user with email={}", dto.getEmail());
		if (empRepository.existsByEmail(dto.getEmail())) {
			log.warn("User already exists with email={}", dto.getEmail());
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
		service.sendUserCreationMail(saved.getEmail(), saved.getUsername(), saved.getRole(), rawPassword);
		return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequestDto dto) throws VerifiedException {
		String username = dto.getUsername();
		String password = dto.getPassword();
		String role = dto.getRole();
		if (role == null) {
			throw new VerifiedException("verified");
		}
		log.debug("Login attempt for username={} with role={}", username, role);
		if (service.validateUser(username, password, role)) {
			String accessToken = jwtUtil.generateToken(username, role);
			String refreshToken = jwtUtil.generateRefreshToken(username, role);
			log.debug("validating user" + dto.getUsername());
			log.debug("validating role" + dto.getRole());
			return ResponseEntity.ok(Map.of("status", "SUCCESS", "username", username, "role", role, "accessToken",
					accessToken, "refreshToken", refreshToken, "expiresIn", 10 * 60));
		} else {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("status", "FAILURE", "message", "Invalid username or password"));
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
		log.info("Password update requested for username={}", username);
		User user = empRepository.findByUsername(username).orElse(null);
		String email = user.getEmail();
		boolean updated = service.updatePassword(username, dto.currentPassword, dto.newPassword);
		if (updated) {
			service.sendPasswordUpdatedMail(email, username);
			return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
		} else {
			return ResponseEntity.status(400).body(Map.of("message", "Current password is wrong"));
		}
	}

	@PostMapping("/uploadProfilePic/{username}")
	public ResponseEntity<?> uploadProfilePic(@PathVariable String username, @RequestParam("file") MultipartFile file) {
		String imageUrl = service.saveProfilePicture(username, file);
		log.info("Profile picture upload requested for username={}", username);
		log.debug("Saved profile image URL={}", imageUrl);
		if (imageUrl != null) {
			return ResponseEntity.ok(Map.of("imageUrl", imageUrl));
		} else {
			return ResponseEntity.status(400).body("Failed to upload image");
		}
	}

	@GetMapping("/profilePic/{username}")
	public ResponseEntity<byte[]> getProfilePic(@PathVariable String username) throws IOException {
		log.debug("Fetching profile picture for username={}", username);
		User user = empRepository.findByUsername(username).orElse(null);
		String filePath = "E:/Angular/Profile_pics/" + user.getProfilePic();
		log.debug("Profile image path={}", filePath);
		if (user == null || user.getProfilePic() == null) {
			log.info("user is there in db.. " + user);
			return ResponseEntity.notFound().build();
		}
		File file = new File(filePath);
		byte[] imageBytes = null;
		try {
			imageBytes = Files.readAllBytes(file.toPath());
		} catch (java.io.IOException e) {
			log.error("Error reading profile picture file: {}", filePath, e);
		}
		return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(imageBytes);
	}

	@PostMapping("/attendance/{username}")
	public ResponseEntity<?> addAttendance(@PathVariable String username, @RequestBody Map<String, String> body) {
		log.info("Attendance update for username={}", username);
		String status = body.get("status");
		log.debug("Attendance status={}", status);
		String mail = body.get("email");
		log.debug("mail is ", mail);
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
		log.info("Info log message");
		log.debug("Debug log message");
		log.error("Error log message");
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
		log.info("username is . " + username);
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
		employees.stream().filter(emp -> emp.getId() > 50).collect(Collectors.toList());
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

	@GetMapping("/tasks/employee")
	public ResponseEntity<List<Task>> getTasksForEmployee() {
		List<Task> task = service.getAllTasks();
		return ResponseEntity.ok(task);
	}

	@Transactional
	@PostMapping("/forgot-password/send-otp")
	public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> req) {
		String email = req.get("email");
		log.info("email... " + email);
		if (!empRepository.existsByEmail(email)) {
			return ResponseEntity.badRequest().body("Email not registered");
		}
		String otp = String.valueOf(100000 + new Random().nextInt(900000));
		PasswordResetOtp entity = new PasswordResetOtp();
		entity.setEmail(email);
		entity.setOtp(otp);
		entity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
		otpRepository.deleteByEmail(email);
		otpRepository.save(entity);
		service.sendOtpMail(email, otp);
		service.sendOtpSms(mobileNum, otp);
		return ResponseEntity.ok(Map.of("message", "OTP sent successfully"));
	}

	@PostMapping("/forgot-password/verify-otp")
	public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> req) {
		String email = req.get("email");
		String otp = req.get("otp");
		PasswordResetOtp otpEntity = otpRepository.findByEmailAndOtp(email, otp).orElse(null);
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
		service.sendPasswordUpdatedMail(email, user.getUsername());
		return ResponseEntity.ok("Password updated successfully");
	}

	@PostMapping("/api/form-response")
	public ResponseEntity<?> receiveForm(@RequestHeader("X-SECRET") String secret, @RequestBody FormResponseDto dto) {
		log.info("Name: " + dto.getName());
		log.info("Email: " + dto.getEmail());
		log.info("Role: " + dto.getRole());
		log.info("Comments: " + dto.getComments());
		return ResponseEntity.ok("Received");
	}

	@GetMapping("/getHolidays")
	public List<Holiday> getHolidays() {
		log.info("Loading holidays started...");
		return holidayService.getAllHolidays();
	}

	@PostMapping("/addHoloday")
	public ResponseEntity<Holiday> addHoliday(@RequestBody Holiday holiday) {
		log.info("holiday frm front end is ..  " + holiday);
		return ResponseEntity.ok(holidayService.addHoliday(holiday));
	}

	@DeleteMapping("/deleteHoliday/{id}")
	public ResponseEntity<Map<String, String>> deleteHoliday(@PathVariable Long id) {
		holidayService.deleteHoliday(id);
		return ResponseEntity.ok(Map.of("message", "Holiday deleted"));
	}

	@PutMapping("/updateHoliday/{id}")
	public ResponseEntity<?> updateHoliday(@PathVariable Long id, @RequestBody Holiday holiday) {
		log.info("id from front end is ..." + id);
		log.info("Holiday data is   " + holiday.getHolidayName());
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

	@PostMapping("/refresh")
	public ResponseEntity<?> refresh(@RequestBody Map<String, String> request) {

		String refreshToken = request.get("refreshToken");

		if (refreshToken == null) {
			return ResponseEntity.badRequest().body("Refresh token is missing");
		}

		if (!jwtUtil.isTokenValid(refreshToken)) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired refresh token");
		}

		String username = jwtUtil.extractUsername(refreshToken);
		String role = jwtUtil.extractRole(refreshToken);

		String newAccess = jwtUtil.generateToken(username, role);
		String newRefresh = jwtUtil.generateRefreshToken(username, role);

		return ResponseEntity.ok(Map.of("accessToken", newAccess, "refreshToken", newRefresh, "expiresIn",
				JwtUtil.REFRESH_EXPIRATION / 1000));
	}

	@PostMapping("/ask")
	public String askAI(@RequestBody ChatRequest request) {
		log.debug("Received chat request: {}", request);
		log.debug("Chat question value: {}", request.getQuestion());
		if (request.getQuestion() == null) {
			log.warn("Chat question is missing in the request");
			return "Question is missing";
		}
		return llmService.callLLM(request.getQuestion());
	}

	@GetMapping("/getAttendance/{userId}")
	public List<UserAttendanceDTO> getAttendance(@PathVariable Long userId) {
		return service.getAttendanceByUserId(userId);
	}

	@PostMapping("/payment")
	public ResponseEntity<PaymentResponse> makePayment(@RequestParam(required = false) String idempotencyKey,
			@RequestBody PaymentRequest paymentRequest) {
		System.out.println("key is   .." + idempotencyKey);
		if (idempotencyKey == null || idempotencyKey.isEmpty()) {
			System.out.println("key is not null");
			idempotencyKey = UUID.randomUUID().toString();
		}
		PaymentResponse paymentResponse = paymentService.processPayment(idempotencyKey, paymentRequest);
		return ResponseEntity.ok().header("Idempotency-Key", idempotencyKey).body(paymentResponse);

	}

	@PostMapping("/laptop/add/{username}")
	public ResponseEntity<LaptopData> addLaptop(@PathVariable String username, @RequestBody LaptopData laptop) {
		laptop.setId(null); 
		laptop.setUsername(username);
		LaptopData saved = laptopRepo.save(laptop);
		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	@GetMapping("/laptop/all")
	public List<LaptopData> getAllLaptops() {
		return laptopRepo.findAll();
	}

	@GetMapping("/laptop/{username}")
	public List<LaptopData> getByUsername(@PathVariable String username) {
		return laptopRepo.findByUsername(username);
	}

	@PutMapping("/laptop/update/{id}")
	public ResponseEntity<LaptopData> updateLaptop(@PathVariable Long id, @RequestBody LaptopData laptop) {
		return laptopRepo.findById(id).map(existing -> {
			existing.setJoiningDate(laptop.getJoiningDate());
			existing.setModel(laptop.getModel());
			existing.setMacAddress(laptop.getMacAddress());
			existing.setProcessor(laptop.getProcessor());
			existing.setSerialNo(laptop.getSerialNo());
			existing.setRam(laptop.getRam());
			existing.setRom(laptop.getRom());
			existing.setSystemType(laptop.getSystemType());
			existing.setMouse(laptop.getMouse());
			existing.setKeyboard(laptop.getKeyboard());
			existing.setGraphicCard(laptop.getGraphicCard());
			// username intentionally NOT updated — locked to the employee
			return ResponseEntity.ok(laptopRepo.save(existing));
		}).orElse(ResponseEntity.notFound().build());
	}

	@DeleteMapping("/laptop/delete/{id}")
	public ResponseEntity<String> deleteLaptop(@PathVariable Long id) {
		if (!laptopRepo.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		laptopRepo.deleteById(id);
		return ResponseEntity.ok("Laptop record deleted");
	}
}
