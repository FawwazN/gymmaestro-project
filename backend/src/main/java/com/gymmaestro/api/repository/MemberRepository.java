package com.gymmaestro.api.repository;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MemberRepository extends JpaRepository<Member, Integer>, JpaSpecificationExecutor<Member> {
    Member findByUser(User user);
}
