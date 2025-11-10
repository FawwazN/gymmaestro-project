package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.*;
import com.gymmaestro.api.model.request.CreateMemberRequest;
import com.gymmaestro.api.model.request.SearchMemberRequest;
import com.gymmaestro.api.model.response.*;
import com.gymmaestro.api.repository.*;
import com.gymmaestro.api.service.MemberActivationService;
import com.gymmaestro.api.spesification.MemberSpecification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemberActivationServiceImpl implements MemberActivationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final MemberRepository memberRepository;
    private final PromoRepository promoRepository;
    private final TransactionRepository transactionRepository;
    private final ScheduleRepository scheduleRepository;
    private final TrainerRepository trainerRepository;

    @Transactional
    @Override
    public MemberResponse activateMember(CreateMemberRequest request) {
        deactivateExpiredMembers();
        User user = userRepository.findById(request.getId_user())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (memberRepository.findAll().stream().anyMatch(m -> m.getUser().getId().equals(user.getId())))
            throw new RuntimeException("User already a member");

        Role userRole = roleRepository.findByRole("MEMBER")
                .orElseThrow(() -> new RuntimeException("Role MEMBER not found"));

        user.setRole(userRole);
        userRepository.save(user);


        Date now = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(now);
        calendar.add(Calendar.MONTH, 1);

        Member newMember = Member.builder()
                .user(user)
                .joinDate(now)
                .expiredDate(calendar.getTime())
                .isActive(true)
                .build();

        memberRepository.save(newMember);

        Promo promo = null;
        if (request.getId_promo() != null) {
            promo = promoRepository.findById(request.getId_promo()).orElse(null);
        }


        Transaction transaction = Transaction.builder()
                .member(newMember)
                .promo(promo)
                .overallTotal(request.getOverall_total())
                .paymentTotal(request.getPayment_total())
                .paymentMethod("ONLINE")
                .idOnlinePayment(request.getId_online_payment())
                .createdAt(new Date())
                .build();

        transactionRepository.saveAndFlush(transaction);

        MemberResponse response = mapToMemberResponse(newMember);

        return response;
    }

    @Transactional
    @Override
    public MemberResponse extendMembership(CreateMemberRequest request) {
        deactivateExpiredMembers();
        User user = userRepository.findById(request.getId_user())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Member member = memberRepository.findAll().stream()
                .filter(m -> m.getUser().getId().equals(user.getId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("User is not a member"));

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(member.getExpiredDate());
        calendar.add(Calendar.MONTH, 1);

        member.setExpiredDate(calendar.getTime());
        member.setIsActive(true);
        memberRepository.saveAndFlush(member);

        Promo promo = null;
        if (request.getId_promo() != null) {
            promo = promoRepository.findById(request.getId_promo()).orElse(null);
        }

        Transaction transaction = Transaction.builder()
                .member(member)
                .promo(promo)
                .overallTotal(request.getOverall_total())
                .paymentTotal(request.getPayment_total())
                .paymentMethod("ONLINE")
                .idOnlinePayment(request.getId_online_payment())
                .createdAt(new Date())
                .build();

        transactionRepository.saveAndFlush(transaction);

        MemberResponse response = mapToMemberResponse(member);

        return response;
    }

    @Override
    public void deleteMember(String userId) {
        deactivateExpiredMembers();
        Member member = memberRepository.findAll().stream()
                .filter(m -> m.getUser().getId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Member not found"));

        User user = userRepository.findById(member.getUser().getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Transaction> transactions = transactionRepository.findAllByMember(member);

        Optional<Role> userRole = roleRepository.findByRole("USER");
        if (userRole.isPresent()) {
            user.setRole(userRole.get());
            userRepository.save(user);
        } else {
            System.err.println("Warning: Role 'USER' not found while deleting member with user ID: " + userId);
        }
        for (Transaction transaction : transactions) {
            transaction.setMember(null);
            transactionRepository.save(transaction);
        }

        List<Schedule> schedulesToDelete = scheduleRepository.findByMember(member);

        Set<Trainer> trainersToUpdate = schedulesToDelete.stream()
                .map(Schedule::getTrainer)
                .collect(Collectors.toSet());

        for (Trainer trainer : trainersToUpdate) {
            trainer.setCapacity(trainer.getCapacity() + 1);
            trainerRepository.save(trainer);
        }
        for (Schedule schedule : schedulesToDelete) {
            scheduleRepository.delete(schedule);
        }

        memberRepository.delete(member);
    }

    @Override
    public Page<MemberResponse> getAll(SearchMemberRequest request) {
        deactivateExpiredMembers();

        if (request.getPage() == null || request.getPage() <= 0) request.setPage(1);
        if (request.getSize() == null || request.getSize() <= 0) request.setSize(10);
        if (request.getSortBy() == null) request.setSortBy("id");
        if (request.getDirection() == null) request.setDirection("DESC");

        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize(), sort);

        Specification<Member> spec = MemberSpecification.getSpecification(request);

        return memberRepository.findAll(spec, pageable).map(this::mapToMemberResponse);
    }



    private MemberResponse mapToMemberResponse(Member member) {
        Transaction transaction = transactionRepository
                .findAll()
                .stream()
                .filter(t -> t.getMember() != null && t.getMember().getId().equals(member.getId()))
                .reduce((first, second) -> second)
                .orElse(null);

        TransactionResponse transactionResponse = null;
        if (transaction != null) {
            transactionResponse = TransactionResponse.builder()
                    .id(transaction.getId())
                    .id_member(transaction.getMember() != null ? transaction.getMember().getId() : null)
                    .id_reservation(null)
                    .id_promo(transaction.getPromo() != null ? transaction.getPromo().getId() : null)
                    .id_cashier(null)
                    .payment_method(transaction.getPaymentMethod())
                    .overall_total(transaction.getOverallTotal())
                    .payment_total(transaction.getPaymentTotal())
                    .paymentStatus(transaction.getPaymentStatus())
                    .build();
        }

        User user = userRepository.findById(member.getUser().getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .address(user.getAddress())
                .birthDate(user.getBirthDate())
                .imageUrl(user.getImageUrl())
                .role(user.getRole().getRole())
                .build();

        return MemberResponse.builder()
                .id(member.getId())
                .user(userResponse)
                .join_date(member.getJoinDate())
                .expired_date(member.getExpiredDate())
                .is_active(member.getIsActive())
                .transaction(transactionResponse)
                .build();
    }

    @Override
    public MemberResponse getMemberById(String userId) {
        deactivateExpiredMembers();
        Member member = memberRepository.findAll().stream()
                .filter(m -> m.getUser().getId().equals(userId) && Boolean.TRUE.equals(m.getIsActive()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Active member not found"));

        return mapToMemberResponse(member);
    }

    private void deactivateExpiredMembers() {
        Date today = new Date();
        List<Member> expiredMembers = memberRepository.findAll().stream()
                .filter(m -> m.getExpiredDate() != null
                        && m.getExpiredDate().before(today)
                        && Boolean.TRUE.equals(m.getIsActive()))
                .toList();

        Role userRole = roleRepository.findByRole("USER")
                .orElseThrow(() -> new RuntimeException("Role MEMBER not found"));

        for (Member member : expiredMembers) {
            List<Schedule> schedulesToDelete = scheduleRepository.findByMember(member);

            Set<Trainer> trainersToUpdate = schedulesToDelete.stream()
                    .map(Schedule::getTrainer)
                    .collect(Collectors.toSet());

            for (Trainer trainer : trainersToUpdate) {
                trainer.setCapacity(trainer.getCapacity() + 1);
                trainerRepository.save(trainer);
            }
            for (Schedule schedule : schedulesToDelete) {
                scheduleRepository.delete(schedule);
            }

            member.setIsActive(false);
            member.getUser().setRole(userRole);
        }

        if (!expiredMembers.isEmpty()) {
            memberRepository.saveAll(expiredMembers);
        }
    }


}
