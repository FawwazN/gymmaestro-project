package com.gymmaestro.api.model.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PagingAndSortingRequest {
    private Integer page;
    private Integer size;
    private String sortBy;

    public Integer getPage() {
        return page <= 0 ? 0 : page - 1;
    }
}
