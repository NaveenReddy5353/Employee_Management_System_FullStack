package com.example.Employee_Management.Util;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import com.example.Employee_Management.Model.User;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class ExcelReader {

    public List<User> readEmployees(String filePath) {
        List<User> employees = new ArrayList<>();
        log.debug("Initial employees list size={}", employees.size());
        log.debug("Reading employees from filePath={}", filePath);
        File f = new File(filePath);
        if (!f.exists()) {
            log.warn("Employee Excel not found at: {}", filePath);
            return employees;
        }

        try (FileInputStream fis = new FileInputStream(f);
             Workbook workbook = new XSSFWorkbook(fis)) {
            log.debug("Loaded workbook={}", workbook);
            Sheet sheet = workbook.getSheetAt(0);
            log.debug("Loaded sheet={}", sheet);
            Iterator<Row> rows = sheet.iterator();
            log.debug("Iterating rows={}", rows);

            // If header exists, skip it if first row contains 'Name' or 'Email'
            if (rows.hasNext()) {
                Row header = rows.next();
                boolean isHeader = false;
                for (Cell c : header) {
                    String v = c.getStringCellValue();
                    if (v != null && (v.toLowerCase().contains("name") || v.toLowerCase().contains("email"))) {
                        isHeader = true;
                        break;
                    }
                }
                if (!isHeader) {
                    // rewind to first row by processing header as data
                    rows = sheet.iterator();
                }
            }

            while (rows.hasNext()) {
                Row row = rows.next();
                Cell nameCell = row.getCell(0);
                Cell emailCell = row.getCell(1);
                if (nameCell == null || emailCell == null) continue;
                String name = getCellString(nameCell);
                String email = getCellString(emailCell);
                if (email == null || email.isEmpty()) continue;
                employees.add(new User(0, name, email, email, null, null, email, email, null));
            }

        } catch (Exception e) {
            log.error("Error reading Excel file: {}", filePath, e);
        }
        return employees;
    }

    private String getCellString(Cell cell) {
        if (cell == null) return "";
        if (cell.getCellType() == CellType.STRING) return cell.getStringCellValue().trim();
        if (cell.getCellType() == CellType.NUMERIC) return String.valueOf((long)cell.getNumericCellValue());
        return cell.toString().trim();
    }
}
