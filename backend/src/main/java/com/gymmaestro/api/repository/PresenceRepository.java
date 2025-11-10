package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Presence;
import com.gymmaestro.api.model.response.PresenceResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface PresenceRepository extends JpaRepository<Presence, Integer>, JpaSpecificationExecutor<Presence> {
    void deleteByMember(Member member);
}
