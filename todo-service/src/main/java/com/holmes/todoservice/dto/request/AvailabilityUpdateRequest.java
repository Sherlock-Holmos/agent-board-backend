package com.holmes.todoservice.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class AvailabilityUpdateRequest {
    private List<AvailabilitySlotRequest> slots;
}
