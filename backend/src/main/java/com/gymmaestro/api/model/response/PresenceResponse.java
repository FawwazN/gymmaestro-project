package com.gymmaestro.api.model.response;

import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PresenceResponse {
    private Integer id_member;
    private String name;
    private Date presenceDate;
}
