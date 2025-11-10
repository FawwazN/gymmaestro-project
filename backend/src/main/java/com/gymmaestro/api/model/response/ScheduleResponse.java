package com.gymmaestro.api.model.response;

import lombok.*;

import java.time.LocalTime;
import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ScheduleResponse {
    private Integer id;
    private Integer id_member;
    private String member_name;
    private Integer id_trainer;
    private String trainer_name;
    private Integer id_session;
    private LocalTime startTime;
    private LocalTime endTime;
    private String day;
    private String status;
    private Date createdAt;
}
