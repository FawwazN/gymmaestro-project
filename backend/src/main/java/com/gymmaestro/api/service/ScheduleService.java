package com.gymmaestro.api.service;

import com.gymmaestro.api.model.request.CreateScheduleRequest;
import com.gymmaestro.api.model.request.SearchScheduleRequest;
import com.gymmaestro.api.model.request.UpdateScheduleRequest;
import com.gymmaestro.api.model.response.ScheduleResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ScheduleService {
    ScheduleResponse requestCreateSchedule(CreateScheduleRequest request);
    ScheduleResponse approvedMember(Integer id);
    ScheduleResponse update(UpdateScheduleRequest request);
    ScheduleResponse requestSessionSchedule(UpdateScheduleRequest request);
    ScheduleResponse approvedSessionSchedule(Integer id);
    ScheduleResponse rejectRequest(Integer id);
    void delete(Integer id);
    Page<ScheduleResponse> getAll(SearchScheduleRequest request);
    ScheduleResponse getById(Integer id);
    ScheduleResponse createSchedule(CreateScheduleRequest request);
}
