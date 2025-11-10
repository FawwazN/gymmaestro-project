package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.model.request.CreateTrainerRequest;
import com.gymmaestro.api.model.request.SearchTrainerRequest;
import com.gymmaestro.api.model.request.UpdateTrainerRequest;
import com.gymmaestro.api.model.response.TrainerResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface TrainerService {
    TrainerResponse create(CreateTrainerRequest request);
    Page<TrainerResponse> getAll(SearchTrainerRequest request);
    TrainerResponse getById(Integer id);
    TrainerResponse update(UpdateTrainerRequest updateTrainer);
    void delete(Integer id);
    TrainerResponse getByUserId(String userId);

}
