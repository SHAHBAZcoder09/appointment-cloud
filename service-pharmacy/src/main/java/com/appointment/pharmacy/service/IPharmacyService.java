package com.appointment.pharmacy.service;

import com.appointment.pharmacy.dto.OrderRequest;
import com.appointment.pharmacy.dto.PrescriptionRequest;
import com.appointment.pharmacy.entity.Medicine;
import com.appointment.pharmacy.entity.PharmacyOrder;
import com.appointment.pharmacy.entity.Prescription;

import java.util.List;

public interface IPharmacyService {
    List<Medicine> listMedicines();
    Medicine addMedicine(Medicine medicine);
    Medicine restock(Integer id, Integer delta);
    Prescription createPrescription(PrescriptionRequest request);
    Prescription resubmitPrescription(Integer id, PrescriptionRequest request);
    Prescription findPrescription(Integer id);
    List<Prescription> listPrescriptions(Integer patientId);
    List<Prescription> listPrescriptionsByDoctor(String doctorName);
    List<Prescription> listAllPrescriptions();
    Prescription reviewPrescription(Integer id, String decision, String reason);
    PharmacyOrder createOrder(OrderRequest request);
    List<PharmacyOrder> listOrders(Integer patientId);
    List<PharmacyOrder> listAllOrders();
    PharmacyOrder updateOrderStatus(Integer id, String status);
}
