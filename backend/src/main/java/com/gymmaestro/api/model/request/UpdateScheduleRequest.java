package com.gymmaestro.api.model.request;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateScheduleRequest {
    private Integer id;
    private Integer id_member;
    private Integer id_trainer;
    private Integer id_session;
    private String day;
}
