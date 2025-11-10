package com.gymmaestro.api.controller;

import com.gymmaestro.api.model.request.FinanceReportRequest;
import com.gymmaestro.api.model.response.PresenceResponse;
import com.gymmaestro.api.model.response.ScheduleResponse;
import com.gymmaestro.api.service.ReportService;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Report", description = "API untuk laporan keuangan, jadwal, dan presensi, termasuk ekspor PDF")
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/finance")
    @Operation(
            summary = "Laporan Keuangan",
            description = "Mengambil laporan keuangan berdasarkan tanggal, metode pembayaran, dan tipe transaksi."
    )
    public ResponseEntity<List<FinanceReportRequest>> getFinanceReport(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date start,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date end,
            @RequestParam(required = false) String method,
            @RequestParam(required = false) String type
    ) {
        return ResponseEntity.ok(reportService.getFinanceReport(start, end, method, type));
    }

    @GetMapping(value = "/finance/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(
            summary = "Export Laporan Keuangan (PDF)",
            description = "Menghasilkan file PDF laporan keuangan berdasarkan filter yang diberikan."
    )
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date start,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date end,
            @RequestParam(required = false) String method,
            @RequestParam(required = false) String type
    ) throws Exception {
        List<FinanceReportRequest> reports = reportService.getFinanceReport(start, end, method, type);

        String folderPath = System.getProperty("java.io.tmpdir") + "/pdf-reports";
        File folder = new File(folderPath);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Failed to create directory: " + folderPath);
        }

        String filePath = folderPath + "/finance-report-" + System.currentTimeMillis() + ".pdf";

        Document document = new Document();
        FileOutputStream fileOut = new FileOutputStream(filePath);
        PdfWriter.getInstance(document, fileOut);
        document.open();

        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);

        table.addCell(new PdfPCell(new Phrase("ID", headFont)));
        table.addCell(new PdfPCell(new Phrase("Date", headFont)));
        table.addCell(new PdfPCell(new Phrase("Member", headFont)));
        table.addCell(new PdfPCell(new Phrase("Type", headFont)));
        table.addCell(new PdfPCell(new Phrase("Original", headFont)));
        table.addCell(new PdfPCell(new Phrase("Discount", headFont)));
        table.addCell(new PdfPCell(new Phrase("Paid", headFont)));
        table.addCell(new PdfPCell(new Phrase("Payment Method", headFont)));

        BigDecimal totalOriginal = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;

        for (FinanceReportRequest dto : reports) {
            table.addCell(dto.getTransactionId());
            table.addCell(String.valueOf(dto.getDate()));
            table.addCell(dto.getMemberName());
            table.addCell(dto.getTransactionType());
            table.addCell(dto.getOriginalAmount() != null ? dto.getOriginalAmount().toString() : "0");
            table.addCell(dto.getDiscountAmount() != null ? dto.getDiscountAmount().toString() : "0");
            table.addCell(dto.getFinalAmount() != null ? dto.getFinalAmount().toString() : "0");
            table.addCell(dto.getPaymentMethod());

            totalOriginal = totalOriginal.add(dto.getOriginalAmount() != null ? dto.getOriginalAmount() : BigDecimal.ZERO);
            totalDiscount = totalDiscount.add(dto.getDiscountAmount() != null ? dto.getDiscountAmount() : BigDecimal.ZERO);
            totalPaid = totalPaid.add(dto.getFinalAmount() != null ? dto.getFinalAmount() : BigDecimal.ZERO);
        }

        PdfPCell totalLabel = new PdfPCell(new Phrase("TOTAL", headFont));
        totalLabel.setColspan(4);
        totalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(totalLabel);
        table.addCell(new PdfPCell(new Phrase(totalOriginal.toString())));
        table.addCell(new PdfPCell(new Phrase(totalDiscount.toString())));
        table.addCell(new PdfPCell(new Phrase(totalPaid.toString())));
        table.addCell(new PdfPCell(new Phrase("")));

        document.add(table);
        document.close();

        File generatedFile = new File(filePath);
        if (!generatedFile.exists()) {
            throw new IOException("PDF file not found: " + filePath);
        }

        byte[] pdfBytes = Files.readAllBytes(generatedFile.toPath());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("finance-report.pdf").build());

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }


    @GetMapping("/schedules")
    @Operation(
            summary = "Laporan Jadwal",
            description = "Mengambil seluruh jadwal sesi yang telah dijadwalkan."
    )
    public ResponseEntity<List<ScheduleResponse>> getSchedules() {
        List<ScheduleResponse> schedules = reportService.getScheduleReport();
        return ResponseEntity.ok(schedules);
    }

    @GetMapping(value = "/schedule/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(
            summary = "Export Laporan Jadwal (PDF)",
            description = "Menghasilkan file PDF dari laporan jadwal sesi."
    )
    public ResponseEntity<byte[]> exportSchedulePdf() throws Exception {
        List<ScheduleResponse> schedules = reportService.getScheduleReport();

        String folderPath = System.getProperty("user.dir") + "/pdf-reports";
        File folder = new File(folderPath);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Failed to create directory: " + folderPath);
        }

        String filePath = folderPath + "/schedule-report-" + System.currentTimeMillis() + ".pdf";

        Document document = new Document();
        FileOutputStream fileOut = new FileOutputStream(filePath);
        PdfWriter.getInstance(document, fileOut);
        document.open();

        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        PdfPTable table = new PdfPTable(8);
        table.setWidthPercentage(100);

        table.addCell(new PdfPCell(new Phrase("ID", headFont)));
        table.addCell(new PdfPCell(new Phrase("Member", headFont)));
        table.addCell(new PdfPCell(new Phrase("Trainer", headFont)));
        table.addCell(new PdfPCell(new Phrase("Session", headFont)));
        table.addCell(new PdfPCell(new Phrase("Start", headFont)));
        table.addCell(new PdfPCell(new Phrase("End", headFont)));
        table.addCell(new PdfPCell(new Phrase("Day", headFont)));
        table.addCell(new PdfPCell(new Phrase("Status", headFont)));

        for (ScheduleResponse dto : schedules) {
            table.addCell(dto.getId().toString());
            table.addCell(dto.getMember_name());
            table.addCell(dto.getTrainer_name());
            table.addCell("Session " + dto.getId_session());
            table.addCell(dto.getStartTime().toString());
            table.addCell(dto.getEndTime().toString());
            table.addCell(dto.getDay());
            table.addCell(dto.getStatus());
        }

        document.add(table);
        document.close();

        byte[] pdfBytes = Files.readAllBytes(Path.of(filePath));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("schedule-report.pdf").build());

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @GetMapping("/presences")
    @Operation(
            summary = "Laporan Kehadiran",
            description = "Mengambil data kehadiran seluruh member."
    )
    public ResponseEntity<List<PresenceResponse>> getPresences() {
        List<PresenceResponse> presences = reportService.getPresenceReport();
        return ResponseEntity.ok(presences);
    }

    @GetMapping(value = "/presence/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(
            summary = "Export Laporan Kehadiran (PDF)",
            description = "Menghasilkan file PDF dari laporan kehadiran member."
    )
    public ResponseEntity<byte[]> exportPresencePdf() throws Exception {
        List<PresenceResponse> presences = reportService.getPresenceReport();

        String folderPath = System.getProperty("user.dir") + "/pdf-reports";
        File folder = new File(folderPath);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Failed to create directory: " + folderPath);
        }

        String filePath = folderPath + "/presence-report-" + System.currentTimeMillis() + ".pdf";

        Document document = new Document();
        FileOutputStream fileOut = new FileOutputStream(filePath);
        PdfWriter.getInstance(document, fileOut);
        document.open();

        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);

        table.addCell(new PdfPCell(new Phrase("ID Member", headFont)));
        table.addCell(new PdfPCell(new Phrase("Name", headFont)));
        table.addCell(new PdfPCell(new Phrase("Presence Date", headFont)));

        for (PresenceResponse presence : presences) {
            table.addCell(presence.getId_member().toString());
            table.addCell(presence.getName());
            table.addCell(presence.getPresenceDate().toString());
        }

        document.add(table);
        document.close();

        byte[] pdfBytes = Files.readAllBytes(Path.of(filePath));
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("presence-report.pdf").build());

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}
