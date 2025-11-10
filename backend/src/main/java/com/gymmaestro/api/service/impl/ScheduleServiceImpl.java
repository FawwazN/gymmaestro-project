package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.*;
import com.gymmaestro.api.model.request.CreateScheduleRequest;
import com.gymmaestro.api.model.request.SearchScheduleRequest;
import com.gymmaestro.api.model.request.UpdateScheduleRequest;
import com.gymmaestro.api.model.response.ScheduleResponse;
import com.gymmaestro.api.repository.*;
import com.gymmaestro.api.service.ScheduleService;
import com.gymmaestro.api.spesification.ScheduleSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final ScheduleRepository scheduleRepository;
    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final SessionRepository sessionRepository;

    @Override
    public ScheduleResponse requestCreateSchedule(CreateScheduleRequest request) {
        Member member = memberRepository.findById(request.getId_member())
                .orElseThrow(() -> new RuntimeException("Member not found"));
        Trainer trainer = trainerRepository.findById(request.getId_trainer())
                .orElseThrow(() -> new RuntimeException("Trainer not found"));

        List<Session> sessions = sessionRepository.findAll();
        if (sessions.isEmpty()) {
            throw new RuntimeException("No session available");
        }
        Session session = sessions.get(new Random().nextInt(sessions.size()));

        Schedule schedule = Schedule.builder()
                .member(member)
                .trainer(trainer)
                .session(session)
                .day("-")
                .status("Request Trainer")
                .createdAt(new Date())
                .build();

        schedule = scheduleRepository.saveAndFlush(schedule);
        return mapToResponse(schedule);
    }

    @Override
    @Transactional
    public ScheduleResponse approvedMember(Integer id) {
        Schedule schedule = scheduleRepository.findById(id).orElseGet(() -> {
            List<Schedule> schedules = scheduleRepository.findAll();
            if (schedules.isEmpty()) {
                throw new RuntimeException("No schedule available");
            }
            Collections.shuffle(schedules);
            return schedules.get(0);
        });
        Trainer trainer = schedule.getTrainer();
        if (trainer.getCapacity() <= 0) {
            throw new RuntimeException("Trainer capacity is full");
        }

        trainer.setCapacity(trainer.getCapacity() - 1);
        trainerRepository.save(trainer);

        Member member = schedule.getMember();

        Schedule approveSchedule = schedule;

        scheduleRepository.delete(schedule);
        approveSchedule.setStatus("Approved Schedule by Trainer");

        List<Session> allSessions = sessionRepository.findAll();
        if (allSessions.isEmpty()) {
            throw new RuntimeException("No sessions available to schedule.");
        }

        Collections.shuffle(allSessions);

        List<DayOfWeek> days = Arrays.asList(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
        );
        Collections.shuffle(days);

        List<Schedule> newSchedules = new ArrayList<>();
        int sessionIndex = 0;
        for (int i = 0; i < 4; i++) {
            if(sessionIndex >= allSessions.size()){
                sessionIndex = 0;
                Collections.shuffle(allSessions);
            }
            Session session = allSessions.get(sessionIndex++);
            DayOfWeek day = days.get(i);
            String dayString = day.toString();

            if (!isScheduleConflict(schedule.getId(), trainer.getId(), session.getId(), dayString)) {
                Schedule newSchedule = Schedule.builder()
                        .member(member)
                        .trainer(trainer)
                        .session(session)
                        .day(dayString)
                        .status("Approved")
                        .createdAt(new Date())
                        .build();
                newSchedules.add(newSchedule);
            }else{
                i--;
            }

        }
        scheduleRepository.saveAll(newSchedules);

        return mapToResponse(approveSchedule);
    }

    private boolean isScheduleConflict(Integer scheduleId, Integer trainerId, Integer sessionId, String day) {
        List<Schedule> existingSchedules = scheduleRepository.findAll();

        for (Schedule existingSchedule : existingSchedules) {
            if (scheduleId != null && existingSchedule.getId().equals(scheduleId)) {
                continue;
            }

            boolean sameTrainer = existingSchedule.getTrainer().getId().equals(trainerId);
            boolean sameSession = existingSchedule.getSession().getId().equals(sessionId);
            boolean sameDay = existingSchedule.getDay().equalsIgnoreCase(day);

            if (sameTrainer && sameSession && sameDay) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ScheduleResponse requestSessionSchedule(UpdateScheduleRequest request){
        Schedule schedule = scheduleRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        Session session = sessionRepository.findById(request.getId_session())
                .orElseThrow(() -> new RuntimeException("Session not found"));

        Schedule scheduleRequest = Schedule.builder()
                .member(schedule.getMember())
                .trainer(schedule.getTrainer())
                .session(session)
                .day(request.getDay())
                .status("Request Schedule")
                .createdAt(schedule.getCreatedAt())
                .build();


        Schedule respon = scheduleRepository.save(scheduleRequest);
        return mapToResponse(respon);
    }

    @Override
    public ScheduleResponse approvedSessionSchedule(Integer id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        Member member = schedule.getMember();
        Trainer trainer = schedule.getTrainer();
        Session session = schedule.getSession();
        String day = schedule.getDay();

        if (isScheduleConflict(schedule.getId(), trainer.getId(), session.getId(), day)) {
            throw new RuntimeException("Schedule conflict detected. Cannot approve this schedule.");
        }

        List<Schedule> schedulesToDelete = scheduleRepository.findByCreatedAt(schedule.getCreatedAt());

        for (Schedule oldSchedule : schedulesToDelete) {
            if (!oldSchedule.getId().equals(schedule.getId())) {
                scheduleRepository.delete(oldSchedule);
            }
        }

        schedule.setStatus("Approved");
        schedule = scheduleRepository.saveAndFlush(schedule);

        return mapToResponse(schedule);
    }


    @Override
    public ScheduleResponse rejectRequest(Integer id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        schedule.setStatus("Reject");

        schedule = scheduleRepository.saveAndFlush(schedule);

        return mapToResponse(schedule);
    }


    @Override
    public ScheduleResponse update(UpdateScheduleRequest request) {
        Schedule schedule = scheduleRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        if (isScheduleConflict(schedule.getId(), request.getId_trainer(), request.getId_session(), request.getDay())) {
            throw new RuntimeException("Schedule conflict detected. Cannot update this schedule.");
        }

        schedule.setMember(memberRepository.findById(request.getId_member())
                .orElseThrow(() -> new RuntimeException("Member not found")));
        schedule.setTrainer(trainerRepository.findById(request.getId_trainer())
                .orElseThrow(() -> new RuntimeException("Trainer not found")));
        schedule.setSession(sessionRepository.findById(request.getId_session())
                .orElseThrow(() -> new RuntimeException("Session not found")));
        schedule.setDay(request.getDay());
        schedule.setStatus("Approved");

        schedule = scheduleRepository.save(schedule);
        return mapToResponse(schedule);
    }


    @Override
    public void delete(Integer id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        scheduleRepository.delete(schedule);
    }

    @Override
    public Page<ScheduleResponse> getAll(SearchScheduleRequest request) {
        if (request.getPage() == null || request.getPage() <= 0) request.setPage(1);
        if (request.getSize() == null || request.getSize() <= 0) request.setSize(10);
        if (request.getSortBy() == null) request.setSortBy("createdAt");
        if (request.getDirection() == null) request.setDirection("DESC");

        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<Schedule> spec = ScheduleSpecification.getSpecification(request);

        return scheduleRepository.findAll(spec, pageable).map(this::mapToResponse);
    }

    @Override
    public ScheduleResponse getById(Integer id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        return mapToResponse(schedule);
    }

    private ScheduleResponse mapToResponse(Schedule schedule) {
        return ScheduleResponse.builder()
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
                .createdAt(schedule.getCreatedAt())
                .build();
    }

    @Override
    public ScheduleResponse createSchedule(CreateScheduleRequest request) {
        Member member = memberRepository.findById(request.getId_member())
                .orElseThrow(() -> new RuntimeException("Member not found"));
        Trainer trainer = trainerRepository.findById(request.getId_trainer())
                .orElseThrow(() -> new RuntimeException("Trainer not found"));
        Session session = sessionRepository.findById(request.getId_session())
                .orElseThrow(() -> new RuntimeException("Session not found"));

        if (isScheduleConflict(null, request.getId_trainer(), request.getId_session(), request.getDay())) {
            throw new RuntimeException("Schedule conflict detected. Cannot create this schedule.");
        }

        Schedule schedule = Schedule.builder()
                .member(member)
                .trainer(trainer)
                .session(session)
                .day(request.getDay())
                .status("Approved")
                .createdAt(new Date())
                .build();

        schedule = scheduleRepository.save(schedule);
        return mapToResponse(schedule);
    }
}
