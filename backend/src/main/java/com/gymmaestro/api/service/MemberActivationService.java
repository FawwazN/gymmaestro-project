package com.gymmaestro.api.service;

import com.gymmaestro.api.model.request.CreateMemberRequest;
import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.model.request.SearchMemberRequest;
import com.gymmaestro.api.model.response.MemberResponse;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface MemberActivationService {
    MemberResponse activateMember(CreateMemberRequest request);
    MemberResponse extendMembership(CreateMemberRequest request);
    void deleteMember(String userId);
    Page<MemberResponse> getAll(SearchMemberRequest request);
    MemberResponse getMemberById(String userId);
}
