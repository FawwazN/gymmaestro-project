package com.gymmaestro.api.model.response;

import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MemberResponse {
    private Integer id;
    private UserResponse user;
    private Date join_date;
    private Date expired_date;
    private Boolean is_active;
    private TransactionResponse transaction;
}
