package com.gymmaestro.api.model.request;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchTransactionRequest {
    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;
    private String transactionType;
    private Date date;
}
