package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TrainerRepository extends JpaRepository<Trainer, Integer>, JpaSpecificationExecutor<Trainer> {
    Optional<Trainer> findByUserId(String userId);
    boolean existsByUserId(String userId);
    Trainer findByUser(User user);
}
