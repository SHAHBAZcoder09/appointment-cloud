package com.appointment.pharmacy.dto;

import lombok.Data;

@Data
public class OrderRequest {
    private Integer prescriptionId;
    private String pickupType = "PICKUP";
}
