package com.example.Employee_Management.Util;


import org.springframework.core.io.ClassPathResource;

import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Slf4j
public class EmailTemplateUtil {

    public static String loadTemplate(String fileName) {
        try {
            ClassPathResource resource =
                    new ClassPathResource("mail-templates/" + fileName);
            log.debug("Loading template: {} (exists={})", fileName, resource.exists());
            try (InputStream inputStream = resource.getInputStream()) {
                return new String(
                        inputStream.readAllBytes(),
                        StandardCharsets.UTF_8
                );
            }

        } catch (Exception e) {
            log.error("Unable to load email template: {}", fileName, e);
            throw new RuntimeException(
                    "Unable to load email template: " + fileName, e
            );
        }
    }
}

