package com.example.Employee_Management.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.Employee_Management.Model.Holiday;
import com.example.Employee_Management.Repository.HolidayRepository;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class HolidayService {

	@Autowired
	private HolidayRepository holidayRepository;

	public List<Holiday> getAllHolidays() {
		return holidayRepository.findAll();
	}

	public Holiday addHoliday(Holiday holiday) {
		log.info("Adding new holiday: name={}, date={}", holiday.getHolidayName(), holiday.getHolidayDate());
		holiday.setCreatedAt(LocalDateTime.now());
		return holidayRepository.save(holiday);
	}

	public ResponseEntity<String> deleteHoliday(Long id) {
		log.info("Deleting holiday with id={}", id);
		holidayRepository.deleteById(id);
		return ResponseEntity.ok("Holiday deleted successfully");
	}

	public void updateHoliday(Long id, Holiday updated) {
		log.info("Updating holiday with id={}", id);
		Holiday existing = holidayRepository.findById(id).orElseThrow(() -> {
			log.error("Holiday not found for id={}", id);
			return new RuntimeException("Holiday not found");
		});
		existing.setHolidayName(updated.getHolidayName());
		existing.setHolidayDate(updated.getHolidayDate());
		existing.setApplicableFor(updated.getApplicableFor());
		existing.setLocation(updated.getLocation());
		existing.setOptional(updated.getOptional());
		holidayRepository.save(existing);
	}

	private List<Holiday> getHolidays() {
		return holidayRepository.findAll(Sort.by("holidayDate"));
	}

	public byte[] generatePdf() throws Exception {
		List<Holiday> holidays = getHolidays();
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		Document document = new Document(PageSize.A4.rotate());
		PdfWriter.getInstance(document, out);
		document.open();
		Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
		Paragraph title = new Paragraph();
		title.setAlignment(Element.ALIGN_CENTER);
		title.setSpacingAfter(20);
		document.add(title);
		PdfPTable table = new PdfPTable(5);
		table.setWidthPercentage(100);
		table.setWidths(new float[] { 2, 2, 4, 3, 5 });
		addPdfHeader(table, "Date", "Day", "Holiday Name");
		for (Holiday h : holidays) {
			table.addCell(h.getHolidayDate().toString());
			table.addCell(h.getHolidayDate().getDayOfWeek().toString());
			table.addCell(h.getHolidayName());
		}
		document.add(table);
		document.close();
		return out.toByteArray();
	}

	public byte[] generateExcel() throws Exception {
		List<Holiday> holidays = getHolidays();
		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Holiday List");
		Row header = sheet.createRow(0);
		String[] columns = { "Date", "Day", "Holiday Name" };
		org.apache.poi.ss.usermodel.CellStyle headerStyle = workbook.createCellStyle();
		org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
		headerFont.setBold(true);
		headerStyle.setFont(headerFont);
		for (int i = 0; i < columns.length; i++) {
			Cell cell = header.createCell(i);
			cell.setCellValue(columns[i]);
			cell.setCellStyle(headerStyle);
		}
		int rowIdx = 1;
		for (Holiday h : holidays) {
			Row row = sheet.createRow(rowIdx++);
			row.createCell(0).setCellValue(h.getHolidayDate().toString());
			row.createCell(1).setCellValue(h.getHolidayDate().getDayOfWeek().toString());
			row.createCell(2).setCellValue(h.getHolidayName());
		}
		for (int i = 0; i < columns.length; i++) {
			sheet.autoSizeColumn(i);
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		workbook.write(out);
		workbook.close();
		return out.toByteArray();
	}

	public byte[] generateWord() throws Exception {
		List<Holiday> holidays = getHolidays();
		XWPFDocument document = new XWPFDocument();
		XWPFParagraph title = document.createParagraph();
		title.setAlignment(ParagraphAlignment.CENTER);
		XWPFRun run = title.createRun();
		run.setBold(true);
		run.setFontSize(18);
		run.setText("Holiday List - 2026");
		XWPFTable table = document.createTable(holidays.size() + 1, 5);
		String[] headers = { "Date", "Day", "Holiday Name" };
		for (int i = 0; i < headers.length; i++) {
			table.getRow(0).getCell(i).setText(headers[i]);
		}
		int row = 1;
		for (Holiday h : holidays) {
			table.getRow(row).getCell(0).setText(h.getHolidayDate().toString());
			table.getRow(row).getCell(1).setText(h.getHolidayDate().getDayOfWeek().toString());
			table.getRow(row).getCell(2).setText(h.getHolidayName());
			row++;
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		document.write(out);
		document.close();
		return out.toByteArray();
	}

	private void addPdfHeader(PdfPTable table, String... headers) {
		Font headerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.BLACK);
		for (String header : headers) {
			PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
			cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
			cell.setPadding(6);
			table.addCell(cell);
		}
	}
}
