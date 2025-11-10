package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Presence;
import com.gymmaestro.api.model.request.PresenceRequest;
import com.gymmaestro.api.model.request.SearchPresenceRequest;
import com.gymmaestro.api.model.response.PresenceResponse;
import org.springframework.data.domain.Page;

import java.util.Date;
import java.util.List;

public interface PresenceService {
    PresenceResponse createPresence(PresenceRequest presence);
    Page<PresenceResponse> getAllPresence(SearchPresenceRequest request);
    List<PresenceResponse> getAllPresenceByDate(Date date);
}
