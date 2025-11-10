package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Schedule;
import com.gymmaestro.api.entity.Session;
import com.gymmaestro.api.entity.Trainer;
import com.gymmaestro.api.model.response.ScheduleResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Integer>, JpaSpecificationExecutor<Schedule> {
    List<Schedule> findByCreatedAtAndStatus(Date createdAt, String status);
    List<Schedule> findByCreatedAt(Date createdAt);
    List<Schedule> findByMember(Member member);
    List<Schedule> findByTrainer(Trainer trainer);
    void deleteByTrainer(Trainer trainer);
    void deleteByMember(Member member);
    void deleteAllBySession(Session session);
}
