package com.gymmaestro.api.controller;

import com.gymmaestro.api.entity.Promo;
import com.gymmaestro.api.model.request.PromoCreateRequest;
import com.gymmaestro.api.model.response.CommonResponse;
import com.gymmaestro.api.model.response.PagingResponse;
import com.gymmaestro.api.model.response.PromoResponse;
import com.gymmaestro.api.service.PromoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PromoControllerTest {

    @Mock
    private PromoService promoService;

    @InjectMocks
    private PromoController promoController;

    @Test
    void createNewPromo_shouldReturnCreatedAndPromoData() {
        PromoCreateRequest request = PromoCreateRequest.builder()
                .promoCode("PROMO10")
                .name("Promo Sepuluh Persen")
                .description("Diskon 10% untuk semua member")
                .discount(BigDecimal.TEN)
                .expiredDate(new Date())
                .build();
        Promo createdPromo = Promo.builder()
                .id(1)
                .promoCode("PROMO10")
                .name("Promo Sepuluh Persen")
                .description("Diskon 10% untuk semua member")
                .discount(BigDecimal.TEN)
                .expiredDate(new Date())
                .build();
        when(promoService.create(request)).thenReturn(createdPromo);

        ResponseEntity<CommonResponse<Promo>> response = promoController.createNewPromo(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.CREATED.value(), response.getBody().getStatusCode());
        assertEquals("Succesfully Created Promo", response.getBody().getMessage());
        assertEquals(createdPromo, response.getBody().getData());
        verify(promoService, times(1)).create(request);
    }

    @Test
    void getPromoById_shouldReturnOkAndPromoData() {
        Integer promoId = 1;
        Promo promo = Promo.builder()
                .id(promoId)
                .promoCode("PROMO20")
                .name("Promo Dua Puluh")
                .description("Diskon 20% untuk member baru")
                .discount(BigDecimal.valueOf(20))
                .expiredDate(new Date())
                .build();
        when(promoService.getById(promoId)).thenReturn(promo);

        ResponseEntity<Promo> response = promoController.getPromoById(promoId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(promo, response.getBody());
        verify(promoService, times(1)).getById(promoId);
    }

    @Test
    void updatePromo_shouldReturnCreatedAndUpdatedPromoData() {
        Promo promoToUpdate = Promo.builder()
                .id(1)
                .promoCode("PROMO10")
                .name("Promo Sepuluh Persen Updated")
                .description("Diskon 10% untuk semua member (Updated)")
                .discount(BigDecimal.TEN)
                .expiredDate(new Date())
                .build();
        when(promoService.update(promoToUpdate)).thenReturn(promoToUpdate);

        ResponseEntity<CommonResponse<Promo>> response = promoController.updatePromo(promoToUpdate);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Succesfully Updated Promo", response.getBody().getMessage());
        assertEquals(promoToUpdate, response.getBody().getData());
        verify(promoService, times(1)).update(promoToUpdate);
    }

    @Test
    void deleteById_shouldReturnOkAndSuccessMessage() {
        Integer promoIdToDelete = 1;
        doNothing().when(promoService).deleteByid(promoIdToDelete);

        ResponseEntity<String> response = promoController.deleteById(promoIdToDelete);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Successfully delete promo", response.getBody());
        verify(promoService, times(1)).deleteByid(promoIdToDelete);
    }

    @Test
    void getAll_shouldReturnOkAndListOfPromoResponsesWithPagination() {
        Integer page = 1;
        Integer size = 10;
        String sortBy = "expiredDate";
        String direction = "asc";
        String promoCode = "PROMO";

        List<PromoResponse> promoList = Arrays.asList(
                PromoResponse.builder().id(1).promoCode("PROMO1").name("Promo Satu").description("Deskripsi 1").discount(BigDecimal.ONE).expiredDate(new Date()).build(),
                PromoResponse.builder().id(2).promoCode("PROMO2").name("Promo Dua").description("Deskripsi 2").discount(BigDecimal.TEN).expiredDate(new Date()).build()
        );
        Page<PromoResponse> promoPage = new PageImpl<>(promoList, PageRequest.of(page - 1, size, Sort.by(Sort.Direction.fromString(direction), sortBy)), promoList.size());

        when(promoService.getAll(any())).thenReturn(promoPage);

        ResponseEntity<CommonResponse<List<PromoResponse>>> response = promoController.getAll(page, size, sortBy, direction, promoCode);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Success Get Promo", response.getBody().getMessage());
        assertEquals(promoList, response.getBody().getData());
        assertNotNull(response.getBody().getPaging());
        assertEquals(promoPage.getTotalPages(), response.getBody().getPaging().getTotalPages());
        assertEquals(promoPage.getTotalElements(), response.getBody().getPaging().getTotalElement());
        assertEquals(page, response.getBody().getPaging().getPage());
        assertEquals(size, response.getBody().getPaging().getSize());
        assertEquals(promoPage.hasNext(), response.getBody().getPaging().getHasNext());
        assertEquals(promoPage.hasPrevious(), response.getBody().getPaging().getHasPrevious());
        verify(promoService, times(1)).getAll(any());
    }

    @Test
    void getAll_withoutPromoCodeFilter_shouldReturnOkAndListOfPromoResponsesWithPagination() {
        Integer page = 1;
        Integer size = 10;
        String sortBy = "expiredDate";
        String direction = "asc";

        List<PromoResponse> promoList = Collections.singletonList(
                PromoResponse.builder().id(3).promoCode("PROMO3").name("Promo Tiga").description("Deskripsi 3").discount(BigDecimal.valueOf(5)).expiredDate(new Date()).build()
        );
        Page<PromoResponse> promoPage = new PageImpl<>(promoList, PageRequest.of(page - 1, size, Sort.by(Sort.Direction.fromString(direction), sortBy)), promoList.size());

        when(promoService.getAll(any())).thenReturn(promoPage);

        ResponseEntity<CommonResponse<List<PromoResponse>>> response = promoController.getAll(page, size, sortBy, direction, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK.value(), response.getBody().getStatusCode());
        assertEquals("Success Get Promo", response.getBody().getMessage());
        assertEquals(promoList, response.getBody().getData());
        assertNotNull(response.getBody().getPaging());
        assertEquals(promoPage.getTotalPages(), response.getBody().getPaging().getTotalPages());
        assertEquals(promoPage.getTotalElements(), response.getBody().getPaging().getTotalElement());
        assertEquals(page, response.getBody().getPaging().getPage());
        assertEquals(size, response.getBody().getPaging().getSize());
        assertEquals(promoPage.hasNext(), response.getBody().getPaging().getHasNext());
        assertEquals(promoPage.hasPrevious(), response.getBody().getPaging().getHasPrevious());
        verify(promoService, times(1)).getAll(any());
    }
}