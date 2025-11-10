package com.gymmaestro.api.model.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchPromoRequest {
    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;
    private String promoCode;

}
