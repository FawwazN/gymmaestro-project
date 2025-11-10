package com.gymmaestro.api.service;

import com.gymmaestro.api.entity.Promo;
import com.gymmaestro.api.model.request.PromoCreateRequest;
import com.gymmaestro.api.model.request.SearchPromoRequest;
import com.gymmaestro.api.model.response.PromoResponse;
import org.springframework.data.domain.Page;

public interface PromoService {
    Promo create(PromoCreateRequest request);
    Promo getById(Integer id);
    Page<PromoResponse> getAll(SearchPromoRequest request);
    Promo update(Promo promo);
    void deleteByid(Integer id);
}
