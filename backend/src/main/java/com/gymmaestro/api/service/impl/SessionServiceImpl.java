package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.Session;
import com.gymmaestro.api.entity.TransactionDetail;
import com.gymmaestro.api.model.request.SearchSessionRequest;
import com.gymmaestro.api.model.request.SessionCreateRequest;
import com.gymmaestro.api.model.response.SessionResponse;
import com.gymmaestro.api.repository.ScheduleRepository;
import com.gymmaestro.api.repository.SessionRepository;
import com.gymmaestro.api.repository.TransactionDetailRepository;
import com.gymmaestro.api.service.SessionService;
import com.gymmaestro.api.spesification.SessionSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {
    private final SessionRepository sessionRepository;
    private final ScheduleRepository scheduleRepository;
    private final TransactionDetailRepository transactionDetailRepository;

    @Override
    public Session create(SessionCreateRequest request) {
        List<Session> conflicts = sessionRepository.findOverlappingSessions(
                request.getStartTime(), request.getEndTime());

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Session time overlaps with an existing session.");
        }

        Session session = Session.builder()
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .price(request.getPrice())
                .createdAt(new Date())
                .build();

        return sessionRepository.saveAndFlush(session);
    }


    @Override
    public Session getById(Integer id) {
        Optional<Session> optionalSession = sessionRepository.findById(id);
        if(optionalSession.isEmpty()) throw new RuntimeException("session not found");
        return optionalSession.get();
    }

    @Override
    public Page<SessionResponse> getAll(SearchSessionRequest request) {
        if(request.getPage() <= 0) request.setPage(1);
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of((request.getPage() - 1 ) , request.getSize() , sort);
        Specification<Session> specification = SessionSpecification.getSpecification(request);
        return sessionRepository.findAll(specification,pageable).map(this::mapToSessionResponse);

    }

    @Override
    public Session update(Session updateSession) {
        Session existingSession = getById(updateSession.getId());

        List<Session> conflicts = sessionRepository.findOverlappingSessions(
                        updateSession.getStartTime(), updateSession.getEndTime()
                ).stream()
                .filter(s -> !s.getId().equals(updateSession.getId()))
                .toList();

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Session time overlaps with another existing session.");
        }

        updateSession.setCreatedAt(existingSession.getCreatedAt());
        return sessionRepository.saveAndFlush(updateSession);
    }


    @Override
    public void deleteById(Integer id) {
        Session currentSession = getById(id);

        scheduleRepository.deleteAllBySession(currentSession);

        List<TransactionDetail> details = transactionDetailRepository.findAllBySession(currentSession);
        for (TransactionDetail detail : details) {
            detail.setSession(null);
        }
        transactionDetailRepository.saveAll(details);

        sessionRepository.delete(currentSession);
    }


    private SessionResponse mapToSessionResponse(Session session){
        return SessionResponse.builder()
                .id(session.getId())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .price(session.getPrice())
                .build();
    }
}
