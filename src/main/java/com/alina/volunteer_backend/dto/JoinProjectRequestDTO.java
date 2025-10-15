package com.alina.volunteer_backend.dto;

import com.alina.volunteer_backend.entities.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JoinProjectRequestDTO {
    private Long projectId;
    private Volunteer volunteer;
    private Project project;
    private LocalDateTime requestDate;
    private ProjectStatus status;
//    private Organization org;
}
