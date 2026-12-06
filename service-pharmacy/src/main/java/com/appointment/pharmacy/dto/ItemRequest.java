package com.appointment.pharmacy.dto;

import lombok.Data;

@Data
public class ItemRequest {
    private Integer medicineId;
    private String dosage;
    private Integer quantity;
}
