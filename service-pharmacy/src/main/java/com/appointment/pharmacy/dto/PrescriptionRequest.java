package com.appointment.pharmacy.dto;

import lombok.Data;

import java.util.List;

@Data
public class PrescriptionRequest {
    private Integer appointmentId;
    private Integer patientId;
    private String doctorName;
    private List<ItemRequest> items;
}
