package com.example.Employee_Management.Service;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.example.Employee_Management.Model.User;
import com.example.Employee_Management.Repository.EmpRepository;

import jakarta.mail.internet.MimeMessage;

@Service
public class PayslipService {

	@Autowired
	private JavaMailSender mailSender;
	
	@Autowired
	private EmpRepository empRepository;

	@Autowired
	EmployeeService employeeService;

	@Value("${payslip.folder}")
	private String payslipFolder;

	@Value("${employee.excel}")
	private String excelFile;

	@Value("${payslip.template}")
	private String payslipTemplate;

	@Value("${test.email:}")
	private String testEmail;

	@Value("${test.mode:false}")
	private boolean testMode;

	@Scheduled(cron = "0 0 9 1 * ?")
	public ResponseEntity<String> sendMonthlyPayslips() {
		LocalDate now = LocalDate.now();
		String monthFormatted = now.format(DateTimeFormatter.ofPattern("yyyy_MM"));
		String monthName = now.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
		System.out.println("===== Payslip Mailer Started for " + monthName + " =====");
		List<User> employees = employeeService.getAllEmployees();
		File folder = new File(payslipFolder);
		if (!folder.exists())
			folder.mkdirs();
		for (User emp : employees) {
			try {
				String baseName = testMode ? emp.getUsername() : emp.getEmail();
				String filename = sanitizeFilename(baseName) + "_" + monthFormatted + ".pdf";
				File pdf = new File(folder, filename);
				System.out.println("Generating payslip for: " + emp.getUsername() + " (" + emp.getEmail() + ")");
				System.out.println("Output File: " + pdf.getAbsolutePath());
				generatePayslipFromTemplate(emp, pdf, monthName);
				sendEmailWithAttachment(emp, pdf, monthName);
				System.out.println("✅ Sent payslip to: " + emp.getEmail());
			} catch (Exception e) {
				System.err.println("❌ Failed for " + emp.getEmail() + ": " + e.getMessage());
				e.printStackTrace();
			}
		}
		System.out.println("===== Payslip Mailer Completed for " + monthName + " =====");
		return null;
	}

	private void sendEmailWithAttachment(User emp, File pdf, String monthName) throws Exception {
		MimeMessage message = mailSender.createMimeMessage();
		MimeMessageHelper helper = new MimeMessageHelper(message, true);
		if (testMode && testEmail != null && !testEmail.isEmpty()) {
			helper.setTo(testEmail);
			System.out.println("📩 Test mode active. Sending to: " + testEmail);
		} else {
			helper.setTo(emp.getEmail());
		}
		helper.setSubject("Payslip for " + monthName);
		String body = "Dear " + emp.getUsername() + ",\n\n" + "Please find attached your payslip for " + monthName
				+ ".\n\n" + "Regards,\nHR Department";
		helper.setText(body);
		FileSystemResource attachment = new FileSystemResource(pdf);
		helper.addAttachment(pdf.getName(), attachment);
		mailSender.send(message);
	}

	private void generatePayslipFromTemplate(User emp, File outputPdf, String monthName) throws IOException {
		File templateFile = new File(payslipTemplate);
		if (!templateFile.exists()) {
			throw new IOException("Template file not found: " + payslipTemplate);
		}
		try (PDDocument document = PDDocument.load(templateFile)) {
			PDPage page = document.getPage(0);
			try (PDPageContentStream cs = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND,
					true, true)) {
				cs.beginText();
				cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
				cs.newLineAtOffset(120, 650); // adjust position based on template
				cs.showText(emp.getUsername());
				cs.endText();
				cs.beginText();
				cs.setFont(PDType1Font.HELVETICA, 11);
				cs.newLineAtOffset(120, 630);
				cs.showText(emp.getEmail());
				cs.endText();
				cs.beginText();
				cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 9);
				cs.newLineAtOffset(70, 40);
				cs.showText("Generated automatically by Payslip Mailer - " + monthName);
				cs.endText();
				cs.close();
			}
			document.save(outputPdf);
			document.close();
		}
	}

	private String sanitizeFilename(String input) {
		return input.replaceAll("[^a-zA-Z0-9@._-]", "_");
	}

	public ResponseEntity<String> sendMonthlyPayslipsToUser(Long id) throws Exception {
		String mail = null;
		String username = null;
		User user = null;
		Optional<User> userOpt = empRepository.findById(id);
		if (userOpt.isPresent()) {
			user = userOpt.get();
			mail = user.getEmail();	
			username= user.getUsername();
		}
		LocalDate now = LocalDate.now();
		String monthFormatted = now.format(DateTimeFormatter.ofPattern("yyyy_MM"));
		String monthName = now.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
		String baseName = testMode ? username : mail;
		String filename = sanitizeFilename(baseName) + "_" + monthFormatted + ".pdf";
		File folder = new File(payslipFolder);
		if (!folder.exists())
			folder.mkdirs();
		File pdf = new File(folder, filename);
		if (!folder.exists())
			folder.mkdirs();
		System.out.println("Generating payslip for: " + user.getUsername() + " (" + user.getEmail() + ")");
		System.out.println("Output File: " + pdf.getAbsolutePath());
		generatePayslipFromTemplate(user, pdf, monthName);
		sendEmailWithAttachment(user, pdf, monthName);
		System.out.println("✅ Sent payslip to: " + user.getEmail());
		return null;
	}
}
