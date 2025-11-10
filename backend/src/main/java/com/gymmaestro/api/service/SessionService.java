package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Session;
import com.gymmaestro.api.model.request.SearchSessionRequest;
import com.gymmaestro.api.model.request.SessionCreateRequest;
import com.gymmaestro.api.model.response.SessionResponse;
import org.springframework.data.domain.Page;

public interface SessionService {
    Session create(SessionCreateRequest request);
    Session getById(Integer id);
    Page<SessionResponse> getAll(SearchSessionRequest request);
    Session update(Session updateSession);
    void deleteById(Integer id);
}
