package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Presence;
import com.gymmaestro.api.entity.Schedule;
import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.model.request.FinanceReportRequest;
import com.gymmaestro.api.model.response.PresenceResponse;
import com.gymmaestro.api.model.response.ScheduleResponse;
import com.gymmaestro.api.repository.PresenceRepository;
import com.gymmaestro.api.repository.ScheduleRepository;
import com.gymmaestro.api.repository.TransactionRepository;
import com.gymmaestro.api.spesification.TransactionSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final TransactionRepository transactionRepository;
    private final ScheduleRepository scheduleRepository;
    private final PresenceRepository presenceRepository;


    public List<FinanceReportRequest> getFinanceReport(Date start, Date end, String method, String type) {
        List<Transaction> transactions = transactionRepository.findAll(
                TransactionSpecification.withFilters(start, end, method, type)
        );

        return transactions.stream().map(tx -> {
            String name = null;

            if (tx.getMember() != null && tx.getMember().getUser() != null) {
                name = tx.getMember().getUser().getName();
            }

            else {
                name = "User non member";
            }

            return FinanceReportRequest.builder()
                    .transactionId("TX-" + tx.getId())
                    .memberName(name)
                    .transactionType(tx.getReservation() != null ? "Reservation" : "Other")
                    .originalAmount(tx.getOverallTotal())
                    .discountAmount(tx.getPromo() != null ? tx.getPromo().getDiscount() : null)
                    .finalAmount(tx.getPaymentTotal())
                    .paymentMethod(tx.getPaymentMethod())
                    .date(tx.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());
    }

    public List<ScheduleResponse> getScheduleReport() {
        List<Schedule> schedules = scheduleRepository.findAll();

        return schedules.stream().map(schedule -> ScheduleResponse.builder()
                .id(schedule.getId())
                .id_member(schedule.getMember().getId())
                .member_name(schedule.getMember().getUser().getName())
                .id_trainer(schedule.getTrainer().getId())
                .trainer_name(schedule.getTrainer().getUser().getName())
                .id_session(schedule.getSession().getId())
                .startTime(schedule.getSession().getStartTime())
                .endTime(schedule.getSession().getEndTime())
                .day(schedule.getDay())
                .status(schedule.getStatus())
                .build()
        ).collect(Collectors.toList());
    }
    public List<PresenceResponse> getPresenceReport() {
        List<Presence> presences = presenceRepository.findAll();

        return presences.stream().map(presence -> PresenceResponse.builder()
                .id_member(presence.getMember().getId())
                .name(presence.getMember().getUser().getName())
                .presenceDate(presence.getPresenceDatetime())
                .build()
        ).collect(Collectors.toList());
    }
}
