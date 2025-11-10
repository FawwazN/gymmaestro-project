package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Presence;
import com.gymmaestro.api.model.request.PresenceRequest;
import com.gymmaestro.api.model.request.SearchPresenceRequest;
import com.gymmaestro.api.model.response.PresenceResponse;
import com.gymmaestro.api.repository.MemberRepository;
import com.gymmaestro.api.repository.PresenceRepository;
import com.gymmaestro.api.service.PresenceService;
import com.gymmaestro.api.spesification.PresenceSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PresenceServiceImpl implements PresenceService {
    private final MemberRepository memberRepository;
    private final PresenceRepository presenceRepository;

    @Transactional
    @Override
    public PresenceResponse createPresence(PresenceRequest request) {
        Member member = memberRepository.findById(request.getId_member())
                .orElseThrow(() -> new RuntimeException("Member not found"));

        Date now = new Date();
        Calendar calNow = Calendar.getInstance();
        calNow.setTime(now);

        boolean alreadyPresent = presenceRepository.findAll().stream()
                .anyMatch(p -> p.getMember().getId().equals(member.getId()) &&
                        isSameDay(p.getPresenceDatetime(), now));

        if (alreadyPresent) {
            throw new RuntimeException("Member has already checked in today");
        }
        Presence presence = Presence.builder()
                .presenceDatetime(now)
                .member(member)
                .build();

        presenceRepository.save(presence);

        PresenceResponse response = toResponse(presence);

        return response;
    }

    @Override
    public Page<PresenceResponse> getAllPresence(SearchPresenceRequest request) {
        if (request.getPage() == null || request.getPage() <= 0) request.setPage(1);
        if (request.getSize() == null || request.getSize() <= 0) request.setSize(10);
        if (request.getSortBy() == null) request.setSortBy("presenceDatetime");
        if (request.getDirection() == null) request.setDirection("DESC");

        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<Presence> spec = PresenceSpecification.getSpecification(request);

        return presenceRepository.findAll(spec, pageable).map(this::toResponse);
    }

    @Override
    public List<PresenceResponse> getAllPresenceByDate(Date date) {
        return presenceRepository.findAll().stream()
                .filter(p -> isSameDay(p.getPresenceDatetime(), date))
                .map(this::toResponse)
                .toList();
    }

    private boolean isSameDay(Date d1, Date d2) {
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(d1);
        cal2.setTime(d2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private PresenceResponse toResponse(Presence presence) {
        return PresenceResponse.builder()
                .id_member(presence.getMember().getId())
                .name(presence.getMember().getUser().getName())
                .presenceDate(presence.getPresenceDatetime())
                .build();
    }

}