package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.Promo;
import com.gymmaestro.api.entity.Transaction;
import com.gymmaestro.api.model.request.PromoCreateRequest;
import com.gymmaestro.api.model.request.SearchPromoRequest;
import com.gymmaestro.api.model.response.PromoResponse;
import com.gymmaestro.api.repository.PromoRepository;
import com.gymmaestro.api.repository.TransactionRepository;
import com.gymmaestro.api.service.PromoService;
import com.gymmaestro.api.spesification.PromoSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PromoServiceImpl implements PromoService {
    private final PromoRepository promoRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public Promo create(PromoCreateRequest request) {
        Promo promo = Promo.builder()
                .promoCode(request.getPromoCode())
                .name(request.getName())
                .description(request.getDescription())
                .discount(request.getDiscount())
                .expiredDate(request.getExpiredDate())
                .createdAt(new Date())
                .build();
        return promoRepository.saveAndFlush(promo);
    }

    @Override
    public Promo getById(Integer id) {
        Optional<Promo> optionalPromo = promoRepository.findById(id);
        if(optionalPromo.isEmpty()) throw new RuntimeException("promo not found");
        return optionalPromo.get();
    }

    @Override
    public Page<PromoResponse> getAll(SearchPromoRequest request) {
        if(request.getPage() <= 0) request.setPage(1);
        Sort sort = Sort.by(Sort.Direction.fromString(request.getDirection()), request.getSortBy());
        Pageable pageable = PageRequest.of((request.getPage() - 1 ) , request.getSize() , sort);
        Specification<Promo> specification = PromoSpecification.getSpecification(request);
        return promoRepository.findAll(specification,pageable).map(this::mapToPromoResponse);
    }

    @Override
    public Promo update(Promo updatePromo) {
        Promo promo = getById(updatePromo.getId());
        updatePromo.setCreatedAt(promo.getCreatedAt());
        return promoRepository.saveAndFlush(updatePromo);
    }

    @Override
    public void deleteByid(Integer id) {
        Promo currentPromo = getById(id);

        List<Transaction> relatedTransactions = transactionRepository.findByPromo(currentPromo);

        for (Transaction transaction : relatedTransactions) {
            transaction.setPromo(null);
        }

        transactionRepository.saveAll(relatedTransactions);

        promoRepository.delete(currentPromo);
    }


    private PromoResponse mapToPromoResponse(Promo promo){
        return PromoResponse.builder()
                .id(promo.getId())
                .promoCode(promo.getPromoCode())
                .name(promo.getName())
                .description(promo.getDescription())
                .discount(promo.getDiscount())
                .expiredDate(promo.getExpiredDate())
                .build();
    }
}
