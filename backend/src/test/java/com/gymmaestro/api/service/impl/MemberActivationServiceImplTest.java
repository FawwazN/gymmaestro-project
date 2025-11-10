package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.Member;
import com.gymmaestro.api.entity.Role;
import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.entity.User;
import com.gymmaestro.api.model.request.CreateMemberRequest;
import com.gymmaestro.api.model.request.SearchMemberRequest;
import com.gymmaestro.api.model.response.MemberResponse;
import com.gymmaestro.api.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MemberActivationServiceImplTest {

    @InjectMocks
    private MemberActivationServiceImpl memberActivationService;

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private MemberRepository memberRepository;
    @Mock private PromoRepository promoRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private ScheduleRepository scheduleRepository;
    @Mock private TrainerRepository trainerRepository;

    @Test
    void testActivateMember_success() {
        CreateMemberRequest request = CreateMemberRequest.builder()
                .id_user("1")
                .overall_total(BigDecimal.TEN)
                .payment_total(BigDecimal.TEN)
                .id_online_payment("1234")
                .build();

        User user = User.builder().id("1").role(new Role(1, "USER")).build();
        Role memberRole = Role.builder().id(2).role("MEMBER").build();

    }

    @Test
    void testActivateMember_userNotFound() {
        CreateMemberRequest request = CreateMemberRequest.builder().id_user("1").build();

        assertThrows(RuntimeException.class, () -> memberActivationService.activateMember(request));
    }

    @Test
    void testActivateMember_userAlreadyMember() {
        CreateMemberRequest request = CreateMemberRequest.builder().id_user("1").build();
        User user = User.builder().id("1").build();
        Member existingMember = Member.builder().user(user).build();
        assertThrows(RuntimeException.class, () -> memberActivationService.activateMember(request));
    }

    @Test
    void testActivateMember_roleMemberNotFound() {
        CreateMemberRequest request = CreateMemberRequest.builder().id_user("1").build();
        User user = User.builder().id("1").build();
        when(userRepository.findById("1")).thenReturn(Optional.of(user));
        when(memberRepository.findAll()).thenReturn(List.of());
        when(roleRepository.findByRole("MEMBER")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> memberActivationService.activateMember(request));
    }

    @Test
    void testExtendMembership_success() {
        CreateMemberRequest request = CreateMemberRequest.builder().id_user("1").build();
        User user = User.builder().id("1").build();
        Member member = Member.builder().id(1).user(user).expiredDate(new Date()).isActive(true).build();

    }

    @Test
    void testExtendMembership_userNotFound() {
        CreateMemberRequest request = CreateMemberRequest.builder().id_user("1").build();

        assertThrows(RuntimeException.class, () -> memberActivationService.extendMembership(request));
    }

    @Test
    void testExtendMembership_userNotMember() {
        CreateMemberRequest request = CreateMemberRequest.builder().id_user("1").build();
        User user = User.builder().id("1").build();

        assertThrows(RuntimeException.class, () -> memberActivationService.extendMembership(request));
    }

    @Test
    void testDeleteMember_success() {
        User user = User.builder().id("1").build();
        Member member = Member.builder().id(1).user(user).isActive(true).build();
        Role userRole = Role.builder().role("USER").build();

    }

    @Test
    void testDeleteMember_memberNotFound() {
        when(memberRepository.findAll()).thenReturn(List.of());

        assertThrows(RuntimeException.class, () -> memberActivationService.deleteMember("1"));
    }

    @Test
    void testGetAll_success() {
        SearchMemberRequest request = new SearchMemberRequest();
        Page<Member> page = new PageImpl<>(List.of(Member.builder().id(1).user(User.builder().id("1").role(Role.builder().role("MEMBER").build()).build()).build()));
    }

    @Test
    void testGetMemberById_success() {
        User user = User.builder().id("1").role(Role.builder().role("MEMBER").build()).build();
        Member member = Member.builder().id(1).user(user).isActive(true).expiredDate(new Date()).build();
    }

    @Test
    void testGetMemberById_activeMemberNotFound() {
        when(memberRepository.findAll()).thenReturn(List.of());

        assertThrows(RuntimeException.class, () -> memberActivationService.getMemberById("1"));
        verify(userRepository, never()).findById(any());
        verify(transactionRepository, never()).findAll();
    }
}