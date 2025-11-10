package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;

@Repository
public interface SessionRepository extends JpaRepository<Session, Integer>, JpaSpecificationExecutor<Session> {
    @Query("SELECT s FROM Session s WHERE " +
            "(s.startTime < :endTime AND s.endTime > :startTime)")
    List<Session> findOverlappingSessions(@Param("startTime") LocalTime startTime,
                                          @Param("endTime") LocalTime endTime);
}

