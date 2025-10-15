package com.alina.volunteer_backend.dto;

import lombok.Data;

@Data
public class ApproveRequestDTO {
    private Long joinRequestId;
    private boolean approved;
}
