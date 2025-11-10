package com.gymmaestro.api.controller;

import com.gymmaestro.api.model.request.CreateMemberRequest;
import com.gymmaestro.api.model.request.SearchMemberRequest;
import com.gymmaestro.api.model.response.MemberResponse;
import com.gymmaestro.api.service.MemberActivationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class MemberActivationControllerTest {

    @InjectMocks
    private MemberActivationController controller;

    @Mock
    private MemberActivationService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void activateMember() {
        CreateMemberRequest request = CreateMemberRequest.builder()
                .id_user("1")
                .id_promo(1)
                .overall_total(BigDecimal.TEN)
                .payment_total(BigDecimal.TEN)
                .id_online_payment("PAY123")
                .build();

        MemberResponse response = MemberResponse.builder()
                .id(1)
                .join_date(new Date())
                .expired_date(new Date())
                .is_active(true)
                .build();

        when(service.activateMember(request)).thenReturn(response);

        ResponseEntity<?> result = controller.activateMember(request);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        verify(service).activateMember(request);
    }

    @Test
    void extendMember() {
        CreateMemberRequest request = CreateMemberRequest.builder()
                .id_user("1")
                .id_promo(1)
                .overall_total(BigDecimal.TEN)
                .payment_total(BigDecimal.TEN)
                .id_online_payment("PAY456")
                .build();

        MemberResponse response = MemberResponse.builder()
                .id(1)
                .is_active(true)
                .build();

        when(service.extendMembership(request)).thenReturn(response);

        ResponseEntity<?> result = controller.extendMember(request);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(service).extendMembership(request);
    }

    @Test
    void deleteMember() {
        String userId = "1";
        doNothing().when(service).deleteMember(userId);

        ResponseEntity<?> result = controller.deleteMember(userId);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(service).deleteMember(userId);
    }

    @Test
    void getAll() {
        MemberResponse member = MemberResponse.builder()
                .id(1)
                .is_active(true)
                .build();

        when(service.getAll(any(SearchMemberRequest.class))).thenReturn(new PageImpl<>(
                List.of(member),
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "id")),
                1
        ));

        ResponseEntity<?> result = controller.getAll(
                1, 10, "id", "desc",
                null, null, null, null, null, null, null
        );

        assertEquals(HttpStatus.OK, result.getStatusCode());
    }


    @Test
    void getMemberById() {
        String userId = "1";
        Integer id_member = 1;
        MemberResponse member = MemberResponse.builder()
                .id(id_member)
                .is_active(true)
                .build();

        when(service.getMemberById(userId)).thenReturn(member);

        ResponseEntity<?> result = controller.getMemberById(userId);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        verify(service).getMemberById(userId);
    }
}
