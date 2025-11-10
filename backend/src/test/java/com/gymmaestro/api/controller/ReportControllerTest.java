package com.gymmaestro.api.controller;

import com.gymmaestro.api.model.request.FinanceReportRequest;
import com.gymmaestro.api.model.response.PresenceResponse;
import com.gymmaestro.api.model.response.ScheduleResponse;
import com.gymmaestro.api.service.ReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ReportService reportService;

    @InjectMocks
    private ReportController reportController;

    @Test
    void getFinanceReport_shouldReturnOkAndListOfReports() {
        Date startDate = new Date();
        Date endDate = new Date();
        String method = "CASH";
        String type = "INCOME";
        List<FinanceReportRequest> expectedReports = Arrays.asList(
                FinanceReportRequest.builder()
                        .transactionId("TRX001")
                        .memberName("John Doe")
                        .transactionType("INCOME")
                        .originalAmount(BigDecimal.valueOf(100000))
                        .discountAmount(BigDecimal.ZERO)
                        .finalAmount(BigDecimal.valueOf(100000))
                        .paymentMethod("CASH")
                        .date(startDate)
                        .build(),
                FinanceReportRequest.builder()
                        .transactionId("TRX002")
                        .memberName("Jane Smith")
                        .transactionType("EXPENSE")
                        .originalAmount(BigDecimal.valueOf(50000))
                        .discountAmount(BigDecimal.valueOf(10000))
                        .finalAmount(BigDecimal.valueOf(40000))
                        .paymentMethod("BANK")
                        .date(endDate)
                        .build()
        );
        when(reportService.getFinanceReport(startDate, endDate, method, type)).thenReturn(expectedReports);

        ResponseEntity<List<FinanceReportRequest>> response = reportController.getFinanceReport(startDate, endDate, method, type);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedReports, response.getBody());
    }

    @Test
    void getFinanceReport_withNoFilters_shouldReturnOkAndListOfReports() {
        List<FinanceReportRequest> expectedReports = Collections.singletonList(
                FinanceReportRequest.builder()
                        .transactionId("TRX003")
                        .memberName("Peter Jones")
                        .transactionType("INCOME")
                        .originalAmount(BigDecimal.valueOf(75000))
                        .discountAmount(BigDecimal.ZERO)
                        .finalAmount(BigDecimal.valueOf(75000))
                        .paymentMethod("E-WALLET")
                        .date(new Date())
                        .build()
        );
        when(reportService.getFinanceReport(null, null, null, null)).thenReturn(expectedReports);

        ResponseEntity<List<FinanceReportRequest>> response = reportController.getFinanceReport(null, null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedReports, response.getBody());
    }


    @Test
    void exportPdf_shouldReturnOkAndPdfContentType() throws Exception {
        when(reportService.getFinanceReport(null, null, null, null)).thenReturn(Collections.emptyList());

        ResponseEntity<byte[]> response = reportController.exportPdf(null, null, null, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("application/pdf", response.getHeaders().getContentType().toString());
        assertEquals("inline; filename=\"finance-report.pdf\"", response.getHeaders().getContentDisposition().toString());
        assertNotNull(response.getBody());
    }

    @Test
    void exportSchedulePdf_shouldReturnOkAndPdfContentType() throws Exception {
        when(reportService.getScheduleReport()).thenReturn(Collections.emptyList());

        ResponseEntity<byte[]> response = reportController.exportSchedulePdf();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("application/pdf", response.getHeaders().getContentType().toString());
        assertEquals("inline; filename=\"schedule-report.pdf\"", response.getHeaders().getContentDisposition().toString());
        assertNotNull(response.getBody());
    }

    @Test
    void exportPresencePdf_shouldReturnOkAndPdfContentType() throws Exception {
        when(reportService.getPresenceReport()).thenReturn(Collections.emptyList());

        ResponseEntity<byte[]> response = reportController.exportPresencePdf();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("application/pdf", response.getHeaders().getContentType().toString());
        assertEquals("inline; filename=\"presence-report.pdf\"", response.getHeaders().getContentDisposition().toString());
        assertNotNull(response.getBody());
    }

    @Test
    void getSchedules_shouldReturnOkAndListOfSchedules() {
        List<ScheduleResponse> expectedSchedules = Arrays.asList(
                ScheduleResponse.builder()
                        .id(1)
                        .member_name("John Doe")
                        .trainer_name("Jane Smith")
                        .id_session(101)
                        .startTime(LocalTime.of(10, 0))
                        .endTime(LocalTime.of(11, 0))
                        .day("Monday")
                        .status("Completed")
                        .build(),
                ScheduleResponse.builder()
                        .id(2)
                        .member_name("Peter Jones")
                        .trainer_name("Mary Johnson")
                        .id_session(102)
                        .startTime(LocalTime.of(11, 0))
                        .endTime(LocalTime.of(12, 0))
                        .day("Tuesday")
                        .status("Scheduled")
                        .build()
        );

        when(reportService.getScheduleReport()).thenReturn(expectedSchedules);

        ResponseEntity<List<ScheduleResponse>> response = reportController.getSchedules();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedSchedules, response.getBody());
    }




    @Test
    void getPresences_shouldReturnOkAndListOfPresences() {
        List<PresenceResponse> expectedPresences = Arrays.asList(
                PresenceResponse.builder()
                        .id_member(1)
                        .name("John Doe")
                        .presenceDate(new Date())
                        .build(),
                PresenceResponse.builder()
                        .id_member(2)
                        .name("Peter Jones")
                        .presenceDate(new Date())
                        .build()
        );

        when(reportService.getPresenceReport()).thenReturn(expectedPresences);

        ResponseEntity<List<PresenceResponse>> response = reportController.getPresences();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedPresences, response.getBody());
    }


    @Test
    void exportPdf_shouldReturnPdfFile() throws Exception {
        Date startDate = new Date();
        Date endDate = new Date();
        String method = "CASH";
        String type = "INCOME";
        List<FinanceReportRequest> reports = Arrays.asList(
                FinanceReportRequest.builder()
                        .transactionId("TRX001")
                        .memberName("John Doe")
                        .transactionType("INCOME")
                        .originalAmount(BigDecimal.valueOf(100000))
                        .discountAmount(BigDecimal.ZERO)
                        .finalAmount(BigDecimal.valueOf(100000))
                        .paymentMethod("CASH")
                        .date(startDate)
                        .build()
        );
        when(reportService.getFinanceReport(startDate, endDate, method, type)).thenReturn(reports);

        ResponseEntity<byte[]> response = reportController.exportPdf(startDate, endDate, method, type);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length > 0);
        assertEquals("application/pdf", response.getHeaders().getContentType().toString());
    }


    @Test
    void exportSchedulePdf_shouldReturnPdfFile() throws Exception {
        List<ScheduleResponse> schedules = Arrays.asList(
                ScheduleResponse.builder()
                        .id(1)
                        .member_name("John Doe")
                        .trainer_name("Jane Smith")
                        .id_session(101)
                        .startTime(LocalTime.of(10, 0))
                        .endTime(LocalTime.of(11, 0))
                        .day("Monday")
                        .status("Completed")
                        .build()
        );
        when(reportService.getScheduleReport()).thenReturn(schedules);

        ResponseEntity<byte[]> response = reportController.exportSchedulePdf();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length > 0);
        assertEquals("application/pdf", response.getHeaders().getContentType().toString());
    }


    @Test
    void exportPresencePdf_shouldReturnPdfFile() throws Exception {
        List<PresenceResponse> presences = Arrays.asList(
                PresenceResponse.builder()
                        .id_member(1)
                        .name("John Doe")
                        .presenceDate(new Date())
                        .build()
        );
        when(reportService.getPresenceReport()).thenReturn(presences);

        ResponseEntity<byte[]> response = reportController.exportPresencePdf();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().length > 0);
        assertEquals("application/pdf", response.getHeaders().getContentType().toString());
    }

}