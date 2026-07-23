package com.example.Employee_Management.Service;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.example.Employee_Management.Util.EmailTemplateUtil;

import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MailService {

	@Autowired
	private JavaMailSender mailSender;

	@Async("mailExecutor")
	public void sendMail(String toEmail, String subject, String templateName, Map<String, String> variables) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
			helper.setTo(toEmail);
			helper.setSubject(subject);
			String template = EmailTemplateUtil.loadTemplate(templateName);
			String body = applyVariables(template, variables);
			helper.setText(body, false);
			mailSender.send(message);
			log.info("Mail sent to={} by thread={}", toEmail, Thread.currentThread().getName());
		} catch (Exception e) {
			log.error("Failed to send mail using template={} to={}", templateName, toEmail, e);
			throw new RuntimeException("Failed to send mail using template: " + templateName, e);
		}
	}

	private String applyVariables(String template, Map<String, String> variables) {
		String result = template;
		for (Map.Entry<String, String> entry : variables.entrySet()) {
			result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
		}
		return result;
	}
}
