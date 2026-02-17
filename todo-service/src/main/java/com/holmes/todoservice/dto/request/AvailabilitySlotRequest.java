package com.holmes.todoservice.dto.request;

import lombok.Data;

import java.time.LocalTime;

@Data
public class AvailabilitySlotRequest {
    private Integer dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String source;
}
