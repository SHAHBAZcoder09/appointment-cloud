package com.appointment.pharmacy.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemRequest {
    private Integer medicineId;
    private String dosage;
    private Integer quantity;
    private BigDecimal doseAmount;
    private String doseUnit;
    private Integer timesPerDay;
    private Integer durationDays;
}
