package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.*;
import com.gymmaestro.api.model.request.FinanceReportRequest;
import com.gymmaestro.api.model.response.PresenceResponse;
import com.gymmaestro.api.model.response.ScheduleResponse;
import com.gymmaestro.api.repository.PresenceRepository;
import com.gymmaestro.api.repository.ScheduleRepository;
import com.gymmaestro.api.repository.TransactionRepository;
import com.gymmaestro.api.spesification.TransactionSpecification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ReportServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private ScheduleRepository scheduleRepository;

    @Mock
    private PresenceRepository presenceRepository;

    @InjectMocks
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetFinanceReport() {
        // Mock data untuk Member, Promo, dan Transaction
        Member mockMember = mock(Member.class);
        User mockUser = mock(User.class);
        Promo mockPromo = mock(Promo.class);

        // Mock transaksi
        Transaction transaction = new Transaction();
        transaction.setId(1);
        transaction.setOverallTotal(BigDecimal.valueOf(100.0));  // Total amount
        transaction.setPaymentTotal(BigDecimal.valueOf(80.0));    // Payment after discount
        transaction.setPaymentMethod("Credit Card");
        transaction.setCreatedAt(new Date());
        transaction.setPromo(mockPromo);
        transaction.setMember(mockMember);

        // Mocking related objects
        when(mockMember.getUser()).thenReturn(mockUser);
        when(mockUser.getName()).thenReturn("John Doe");
        when(mockPromo.getDiscount()).thenReturn(BigDecimal.valueOf(20.0)); // Discount value

        // Mocking repository to return a list of transactions
        when(transactionRepository.findAll(any(Specification.class)))
                .thenReturn(Collections.singletonList(transaction));  // Return 1 mocked transaction

        // Mengatur tanggal filter
        Date startDate = new Date();
        Date endDate = new Date();

        // Memanggil service method
        List<FinanceReportRequest> report = reportService.getFinanceReport(startDate, endDate, "Credit Card", "reservation");

        // Memverifikasi hasil
        assertNotNull(report);
        assertEquals(1, report.size());  // Harus ada 1 transaksi yang dikembalikan

        // Memverifikasi detail laporan
        FinanceReportRequest reportData = report.get(0);
        assertEquals("TX-1", reportData.getTransactionId());
        assertEquals("John Doe", reportData.getMemberName());
        assertEquals(BigDecimal.valueOf(100.0), reportData.getOriginalAmount());
        assertEquals(BigDecimal.valueOf(20.0), reportData.getDiscountAmount());
        assertEquals(BigDecimal.valueOf(80.0), reportData.getFinalAmount());
        assertEquals("Credit Card", reportData.getPaymentMethod());
    }

    @Test
    void testGetScheduleReport() {
        // Prepare mock data for Schedule, Member, and User
        Member mockMember = mock(Member.class);
        User mockUser = mock(User.class);
        Trainer mockTrainer = mock(Trainer.class);
        Session mockSession = mock(Session.class);

        Schedule schedule = new Schedule();
        schedule.setId(1);
        schedule.setMember(mockMember);
        schedule.setTrainer(mockTrainer);
        schedule.setSession(mockSession);
        schedule.setDay("Monday");
        schedule.setStatus("Scheduled");

        // Mocking methods for Member and User
        when(mockMember.getId()).thenReturn(1);
        when(mockMember.getUser()).thenReturn(mockUser);
        when(mockUser.getName()).thenReturn("John Doe");

        // Mocking Trainer and User
        when(mockTrainer.getId()).thenReturn(1);
        when(mockTrainer.getUser()).thenReturn(mockUser);

        // Mocking Session startTime and endTime with LocalTime
        LocalTime startTime = LocalTime.of(9, 0);  // 09:00
        LocalTime endTime = LocalTime.of(10, 0);   // 10:00
        when(mockSession.getStartTime()).thenReturn(startTime);
        when(mockSession.getEndTime()).thenReturn(endTime);

        // Mocking repository
        when(scheduleRepository.findAll()).thenReturn(Collections.singletonList(schedule));

        // Call the service method
        List<ScheduleResponse> report = reportService.getScheduleReport();

        // Verify results
        assertNotNull(report);
        assertEquals(1, report.size());
        assertEquals("John Doe", report.get(0).getMember_name());
        assertEquals("John Doe", report.get(0).getTrainer_name());
        assertEquals("Scheduled", report.get(0).getStatus());
        assertEquals(startTime, report.get(0).getStartTime());
        assertEquals(endTime, report.get(0).getEndTime());
    }

    @Test
    void testGetPresenceReport() {
        // Prepare mock data
        Member mockMember = mock(Member.class);
        User mockUser = mock(User.class);

        Presence presence = new Presence();
        presence.setId(1);
        presence.setPresenceDatetime(new Date());
        presence.setMember(mockMember);

        when(mockMember.getId()).thenReturn(1);
        when(mockMember.getUser()).thenReturn(mockUser);
        when(mockUser.getName()).thenReturn("John Doe");

        when(presenceRepository.findAll()).thenReturn(Collections.singletonList(presence));

        // Call the service method
        List<PresenceResponse> report = reportService.getPresenceReport();

        // Verify results
        assertNotNull(report);
        assertEquals(1, report.size());
        assertEquals("John Doe", report.get(0).getName());
        assertNotNull(report.get(0).getPresenceDate());
    }
}
