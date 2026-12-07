package com.appointment.pharmacy.service.impl;

import com.appointment.common.entity.Result;
import com.appointment.common.entity.Appointment;
import com.appointment.common.entity.Patient;
import com.appointment.pharmacy.client.AppointmentClient;
import com.appointment.pharmacy.dto.ItemRequest;
import com.appointment.pharmacy.dto.OrderRequest;
import com.appointment.pharmacy.dto.PrescriptionRequest;
import com.appointment.pharmacy.entity.Medicine;
import com.appointment.pharmacy.entity.PharmacyOrder;
import com.appointment.pharmacy.entity.Prescription;
import com.appointment.pharmacy.entity.PrescriptionItem;
import com.appointment.pharmacy.mapper.MedicineMapper;
import com.appointment.pharmacy.mapper.OrderItemMapper;
import com.appointment.pharmacy.mapper.PharmacyOrderMapper;
import com.appointment.pharmacy.mapper.PrescriptionItemMapper;
import com.appointment.pharmacy.mapper.PrescriptionMapper;
import com.appointment.common.exception.BizException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PharmacyServiceImplTest {

    private final MedicineMapper medicineMapper = mock(MedicineMapper.class);
    private final PrescriptionMapper prescriptionMapper = mock(PrescriptionMapper.class);
    private final PrescriptionItemMapper prescriptionItemMapper = mock(PrescriptionItemMapper.class);
    private final PharmacyOrderMapper pharmacyOrderMapper = mock(PharmacyOrderMapper.class);
    private final OrderItemMapper orderItemMapper = mock(OrderItemMapper.class);
    private final AppointmentClient appointmentClient = mock(AppointmentClient.class);
    private final PharmacyServiceImpl service = new PharmacyServiceImpl();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "medicineMapper", medicineMapper);
        ReflectionTestUtils.setField(service, "prescriptionMapper", prescriptionMapper);
        ReflectionTestUtils.setField(service, "prescriptionItemMapper", prescriptionItemMapper);
        ReflectionTestUtils.setField(service, "pharmacyOrderMapper", pharmacyOrderMapper);
        ReflectionTestUtils.setField(service, "orderItemMapper", orderItemMapper);
        ReflectionTestUtils.setField(service, "appointmentClient", appointmentClient);
    }

    @Test
    void reviewApprovesOnlyReceivedPrescriptions() {
        Prescription prescription = new Prescription();
        prescription.setId(7);
        prescription.setStatus("RECEIVED");
        when(prescriptionMapper.selectById(7)).thenReturn(prescription);
        when(prescriptionItemMapper.selectList(any())).thenReturn(List.of());

        Prescription result = service.reviewPrescription(7, "APPROVED", null);

        assertEquals("APPROVED", result.getStatus());
        verify(prescriptionMapper).updateById(prescription);
    }

    @Test
    void reviewRejectsPrescriptionWithReason() {
        Prescription prescription = new Prescription();
        prescription.setId(8);
        prescription.setStatus("RECEIVED");
        when(prescriptionMapper.selectById(8)).thenReturn(prescription);
        when(prescriptionItemMapper.selectList(any())).thenReturn(List.of());

        Prescription result = service.reviewPrescription(8, "REJECTED", "Clarify the dose");

        assertEquals("REJECTED", result.getStatus());
        assertEquals("Clarify the dose", result.getRejectReason());
    }

    @Test
    void reviewFailsWhenPrescriptionWasAlreadyReviewed() {
        Prescription prescription = new Prescription();
        prescription.setId(9);
        prescription.setStatus("APPROVED");
        when(prescriptionMapper.selectById(9)).thenReturn(prescription);

        assertThrows(BizException.class, () -> service.reviewPrescription(9, "REJECTED", "late"));
    }

    @Test
    void createOrderReservesStockWithoutDeductingIt() {
        Prescription prescription = approvedPrescription(11);
        PrescriptionItem item = item(11, 1, 2);
        Medicine medicine = medicine(1, 10, 0, "Paracetamol 500mg");

        when(prescriptionMapper.selectById(11)).thenReturn(prescription);
        when(prescriptionItemMapper.selectList(any())).thenReturn(List.of(item));
        when(medicineMapper.selectBatchIds(any())).thenReturn(List.of(medicine));
        when(medicineMapper.update(any(), any())).thenReturn(1);

        PharmacyOrder order = service.createOrder(orderRequest(11));

        assertEquals("RESERVED", order.getStatus());
        assertEquals(new BigDecimal("5.00"), order.getTotalAmount());
        verify(medicineMapper).update(any(), any());
        verify(prescriptionMapper).updateById(prescription);
        assertEquals("ORDERED", prescription.getStatus());
    }

    @Test
    void cancelReleasesReservationAndReopensPrescription() {
        PharmacyOrder order = new PharmacyOrder();
        order.setId(12);
        order.setStatus("RESERVED");
        order.setPrescriptionId(11);
        Prescription prescription = approvedPrescription(11);
        prescription.setStatus("ORDERED");
        when(pharmacyOrderMapper.selectById(12)).thenReturn(order);
        when(orderItemMapper.selectList(any())).thenReturn(List.of(orderItem(12, 1, 2)));
        when(medicineMapper.selectBatchIds(any())).thenReturn(List.of(medicine(1, 10, 2, "Paracetamol 500mg")));
        when(medicineMapper.update(any(), any())).thenReturn(1);
        when(prescriptionMapper.selectById(11)).thenReturn(prescription);

        PharmacyOrder result = service.updateOrderStatus(12, "CANCELLED");

        assertEquals("CANCELLED", result.getStatus());
        assertEquals("APPROVED", prescription.getStatus());
    }

    @Test
    void dispenseDeductsStockAndReservation() {
        PharmacyOrder order = new PharmacyOrder();
        order.setId(13);
        order.setStatus("READY");
        order.setPrescriptionId(11);
        Prescription prescription = approvedPrescription(11);
        prescription.setStatus("ORDERED");
        when(pharmacyOrderMapper.selectById(13)).thenReturn(order);
        when(orderItemMapper.selectList(any())).thenReturn(List.of(orderItem(13, 1, 2)));
        when(medicineMapper.selectBatchIds(any())).thenReturn(List.of(medicine(1, 10, 2, "Paracetamol 500mg")));
        when(medicineMapper.update(any(), any())).thenReturn(1);
        when(prescriptionMapper.selectById(11)).thenReturn(prescription);

        PharmacyOrder result = service.updateOrderStatus(13, "DISPENSED");

        assertEquals("DISPENSED", result.getStatus());
        assertEquals("DISPENSED", prescription.getStatus());
        verify(medicineMapper).update(any(), any());
    }

    @Test
    void createPrescriptionSupportsMultipleMedicinesWithStructuredDosage() {
        Appointment appointment = completedAppointment(20, 13, "Dr. Hamza Sheikh", "Sara Ali");
        when(appointmentClient.findById(20)).thenReturn(Result.ok(appointment));
        when(prescriptionMapper.selectCount(any())).thenReturn(0L);
        when(medicineMapper.selectBatchIds(any())).thenReturn(List.of(
                medicine(1, 120, 0, "Paracetamol 500mg"),
                medicine(6, 200, 0, "Vitamin C 500mg")));
        when(prescriptionMapper.insert(any())).thenAnswer(invocation -> {
            Prescription p = invocation.getArgument(0);
            p.setId(30);
            return 1;
        });
        when(prescriptionItemMapper.insertBatch(any())).thenReturn(2);

        PrescriptionRequest request = new PrescriptionRequest();
        request.setAppointmentId(20);
        request.setDoctorName("Dr. Hamza Sheikh");
        request.setItems(List.of(
                itemRequest(1, 1, 2, 5),
                itemRequest(6, 1, 1, 20)));

        Prescription result = service.createPrescription(request);

        assertEquals("RECEIVED", result.getStatus());
        assertEquals("Sara Ali", result.getPatientName());
        assertEquals(2, result.getItems().size());
        assertEquals(2, result.getItems().get(0).getTimesPerDay());
        assertEquals("1 tablet · 2×/day · 5 days", result.getItems().get(0).getDosage());
        verify(prescriptionMapper).insert(any(Prescription.class));
        verify(prescriptionItemMapper).insertBatch(any());
    }

    @Test
    void createPrescriptionBlocksSecondActivePrescriptionForSameVisit() {
        Appointment appointment = completedAppointment(20, 13, "Dr. Hamza Sheikh", "Sara Ali");
        when(appointmentClient.findById(20)).thenReturn(Result.ok(appointment));
        when(prescriptionMapper.selectCount(any())).thenReturn(1L);

        PrescriptionRequest request = new PrescriptionRequest();
        request.setAppointmentId(20);
        request.setDoctorName("Dr. Hamza Sheikh");
        request.setItems(List.of(itemRequest(1, 1, 1, 1)));

        BizException ex = assertThrows(BizException.class, () -> service.createPrescription(request));
        assertEquals(400, ex.getCode());
    }

    @Test
    void resubmitRejectedPrescriptionReplacesItemsAndClearsReason() {
        Prescription prescription = new Prescription();
        prescription.setId(31);
        prescription.setAppointmentId(21);
        prescription.setDoctorName("Dr. Hamza Sheikh");
        prescription.setStatus("REJECTED");
        prescription.setRejectReason("Clarify the dose");
        when(prescriptionMapper.selectById(31)).thenReturn(prescription);
        when(prescriptionMapper.selectCount(any())).thenReturn(0L);
        when(medicineMapper.selectBatchIds(any())).thenReturn(List.of(
                medicine(3, 60, 0, "Amoxicillin 250mg"),
                medicine(8, 54, 0, "Antiseptic Cream 30g")));
        when(prescriptionItemMapper.insertBatch(any())).thenReturn(2);

        PrescriptionRequest request = new PrescriptionRequest();
        request.setDoctorName("Dr. Hamza Sheikh");
        request.setItems(List.of(
                itemRequest(3, 1, 2, 5),
                itemRequest(8, 1, 2, 5)));

        Prescription result = service.resubmitPrescription(31, request);

        assertEquals("RECEIVED", result.getStatus());
        assertEquals(null, result.getRejectReason());
        assertEquals(2, result.getItems().size());
        verify(prescriptionItemMapper).delete(any());
        verify(prescriptionMapper).update(any(), any());
    }

    @Test
    void resubmitBlockedWhenAnotherActivePrescriptionExists() {
        Prescription prescription = new Prescription();
        prescription.setId(32);
        prescription.setAppointmentId(22);
        prescription.setDoctorName("Dr. Hamza Sheikh");
        prescription.setStatus("REJECTED");
        when(prescriptionMapper.selectById(32)).thenReturn(prescription);
        when(prescriptionMapper.selectCount(any())).thenReturn(1L);

        PrescriptionRequest request = new PrescriptionRequest();
        request.setDoctorName("Dr. Hamza Sheikh");
        request.setItems(List.of(itemRequest(1, 1, 1, 1)));

        assertThrows(BizException.class, () -> service.resubmitPrescription(32, request));
    }

    private static Appointment completedAppointment(int id, int patientId, String doctorName, String patientName) {
        Appointment appointment = new Appointment();
        appointment.setId(id);
        appointment.setPatientId(patientId);
        appointment.setStatus("COMPLETED");
        Patient patient = new Patient();
        patient.setId(patientId);
        patient.setName(patientName);
        appointment.setPatient(patient);
        com.appointment.common.entity.DoctorSchedule schedule = new com.appointment.common.entity.DoctorSchedule();
        schedule.setDoctorName(doctorName);
        appointment.setSchedule(schedule);
        return appointment;
    }

    private static ItemRequest itemRequest(int medicineId, int quantity, int timesPerDay, int durationDays) {
        ItemRequest item = new ItemRequest();
        item.setMedicineId(medicineId);
        item.setQuantity(quantity);
        item.setDoseAmount(BigDecimal.ONE);
        item.setDoseUnit("tablet");
        item.setTimesPerDay(timesPerDay);
        item.setDurationDays(durationDays);
        return item;
    }

    private static Prescription approvedPrescription(int id) {
        Prescription p = new Prescription();
        p.setId(id);
        p.setStatus("APPROVED");
        p.setPatientId(1);
        p.setPatientName("Denji");
        return p;
    }

    private static PrescriptionItem item(int prescriptionId, int medicineId, int quantity) {
        PrescriptionItem item = new PrescriptionItem();
        item.setPrescriptionId(prescriptionId);
        item.setMedicineId(medicineId);
        item.setQuantity(quantity);
        return item;
    }

    private static Medicine medicine(int id, int stock, int reservedStock, String name) {
        Medicine m = new Medicine();
        m.setId(id);
        m.setName(name);
        m.setStock(stock);
        m.setReservedStock(reservedStock);
        m.setPrice(new BigDecimal("2.50"));
        m.setActive(true);
        return m;
    }

    private static OrderRequest orderRequest(int prescriptionId) {
        OrderRequest request = new OrderRequest();
        request.setPrescriptionId(prescriptionId);
        request.setPickupType("PICKUP");
        return request;
    }

    private static com.appointment.pharmacy.entity.OrderItem orderItem(int orderId, int medicineId, int quantity) {
        com.appointment.pharmacy.entity.OrderItem item = new com.appointment.pharmacy.entity.OrderItem();
        item.setOrderId(orderId);
        item.setMedicineId(medicineId);
        item.setQuantity(quantity);
        return item;
    }
}
