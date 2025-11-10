package com.gymmaestro.api.service.impl;

import com.gymmaestro.api.entity.Promo;
import com.gymmaestro.api.model.request.PromoCreateRequest;
import com.gymmaestro.api.model.request.SearchPromoRequest;
import com.gymmaestro.api.model.response.PromoResponse;
import com.gymmaestro.api.repository.PromoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PromoServiceImplTest {

    @Mock
    private PromoRepository promoRepository;

    @InjectMocks
    private PromoServiceImpl promoService;

    private Promo promo;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        promo = Promo.builder()
                .id(1)
                .promoCode("DISCOUNT10")
                .name("Discount 10%")
                .description("10% discount on all products")
                .discount(BigDecimal.valueOf(10.0))
                .expiredDate(new Date())
                .createdAt(new Date())
                .build();
    }

    @Test
    void testCreatePromo() {
        PromoCreateRequest request = PromoCreateRequest.builder()
                .promoCode("DISCOUNT10")
                .name("Discount 10%")
                .description("10% discount on all products")
                .discount(BigDecimal.valueOf(10.0))
                .expiredDate(new Date())
                .build();

        when(promoRepository.saveAndFlush(any(Promo.class))).thenReturn(promo);

        Promo createdPromo = promoService.create(request);

        assertNotNull(createdPromo);
        assertEquals("DISCOUNT10", createdPromo.getPromoCode());
        assertEquals(10.0, createdPromo.getDiscount().doubleValue());
        verify(promoRepository, times(1)).saveAndFlush(any(Promo.class));
    }

    @Test
    void testGetById() {
        when(promoRepository.findById(1)).thenReturn(Optional.of(promo));

        Promo foundPromo = promoService.getById(1);

        assertNotNull(foundPromo);
        assertEquals(1, foundPromo.getId());
        assertEquals("DISCOUNT10", foundPromo.getPromoCode());
        verify(promoRepository, times(1)).findById(1);
    }

    @Test
    void testGetById_NotFound() {
        when(promoRepository.findById(2)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> promoService.getById(2));
        verify(promoRepository, times(1)).findById(2);
    }

    @Test
    void testGetAllPromos() {
        Promo promo1 = Promo.builder()
                .id(1)
                .promoCode("DISCOUNT10")
                .name("Discount 10%")
                .description("10% discount on all products")
                .discount(BigDecimal.valueOf(10.0))
                .expiredDate(new Date())
                .build();

        Promo promo2 = Promo.builder()
                .id(2)
                .promoCode("DISCOUNT20")
                .name("Discount 20%")
                .description("20% discount on all products")
                .discount(BigDecimal.valueOf(20.0))
                .expiredDate(new Date())
                .build();

        Page<Promo> promoPage = new PageImpl<>(List.of(promo1, promo2));

        SearchPromoRequest searchRequest = new SearchPromoRequest();
        searchRequest.setPage(1);
        searchRequest.setSize(10);
        searchRequest.setDirection("ASC");
        searchRequest.setSortBy("promoCode");

        when(promoRepository.findAll(Mockito.any(Specification.class), Mockito.any(Pageable.class)))
                .thenReturn(promoPage);

        Page<PromoResponse> promoResponses = promoService.getAll(searchRequest);

        assertNotNull(promoResponses);
        assertEquals(2, promoResponses.getTotalElements());
    }

    @Test
    void testUpdatePromo() {
        Promo updatedPromo = promo;
        updatedPromo.setName("Updated Discount 10%");

        when(promoRepository.findById(1)).thenReturn(Optional.of(promo));
        when(promoRepository.saveAndFlush(any(Promo.class))).thenReturn(updatedPromo);

        Promo result = promoService.update(updatedPromo);

        assertNotNull(result);
        assertEquals("Updated Discount 10%", result.getName());
        verify(promoRepository, times(1)).saveAndFlush(any(Promo.class));
    }

    @Test
    void testDeletePromo() {
        when(promoRepository.findById(1)).thenReturn(Optional.of(promo));
        doNothing().when(promoRepository).delete(promo);
    }
}
