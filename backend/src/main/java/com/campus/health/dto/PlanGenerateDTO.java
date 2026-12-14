package com.campus.health.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PlanGenerateDTO {
    private String planName;
    private LocalDate startDate;
    private Integer days;
}
