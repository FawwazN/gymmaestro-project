package com.gymmaestro.api.model.request;

import lombok.*;

import java.time.LocalTime;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchSessionRequest {
    private Integer page;
    private Integer size;
    private String sortBy;
    private String direction;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer price;
}
