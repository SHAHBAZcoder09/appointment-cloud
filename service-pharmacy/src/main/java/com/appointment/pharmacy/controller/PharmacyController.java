package com.appointment.pharmacy.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.appointment.common.entity.Result;
import com.appointment.common.exception.BizException;
import com.appointment.pharmacy.dto.OrderRequest;
import com.appointment.pharmacy.dto.PrescriptionRequest;
import com.appointment.pharmacy.entity.Medicine;
import com.appointment.pharmacy.entity.PharmacyOrder;
import com.appointment.pharmacy.entity.Prescription;
import com.appointment.pharmacy.security.AdminOnly;
import com.appointment.pharmacy.security.DoctorOnly;
import com.appointment.pharmacy.security.PharmacistOnly;
import com.appointment.pharmacy.security.PharmacyStaff;
import com.appointment.pharmacy.service.IPharmacyService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pharmacy")
public class PharmacyController {

    @Resource
    private IPharmacyService pharmacyService;

    @GetMapping("/medicines")
    public Result<List<Medicine>> medicines() {
        return Result.ok(pharmacyService.listMedicines());
    }

    @AdminOnly
    @PostMapping("/medicine/add")
    public Result<Medicine> addMedicine(@RequestBody Medicine medicine) {
        return Result.ok(pharmacyService.addMedicine(medicine));
    }

    @AdminOnly
    @PostMapping("/medicine/stock/{id}")
    public Result<Medicine> restock(@PathVariable Integer id,
                                    @RequestParam(defaultValue = "10") Integer delta) {
        return Result.ok(pharmacyService.restock(id, delta));
    }

    @DoctorOnly
    @PostMapping("/prescription")
    public Result<Prescription> createPrescription(@RequestBody PrescriptionRequest request,
                                                   @RequestHeader(value = "X-User-Role", required = false) String role,
                                                   @RequestHeader(value = "X-Display-Name", required = false) String displayName) {
        if ("DOCTOR".equalsIgnoreCase(role)
                && (displayName == null || !displayName.equals(request.getDoctorName()))) {
            return Result.fail(403, "You can only prescribe for your own appointments");
        }
        return Result.ok(pharmacyService.createPrescription(request));
    }

    @DoctorOnly
    @PutMapping("/prescription/{id}")
    public Result<Prescription> resubmitPrescription(@PathVariable Integer id,
                                                     @RequestBody PrescriptionRequest request,
                                                     @RequestHeader(value = "X-Display-Name", required = false) String displayName) {
        if (displayName == null || request == null || !displayName.equals(request.getDoctorName())) {
            return Result.fail(403, "You can only edit your own prescriptions");
        }
        return Result.ok(pharmacyService.resubmitPrescription(id, request));
    }

    @DoctorOnly
    @GetMapping("/prescriptions/doctor/{doctorName}")
    public Result<List<Prescription>> doctorPrescriptions(@PathVariable String doctorName,
                                                         @RequestHeader(value = "X-Display-Name", required = false) String displayName) {
        if (displayName == null || !displayName.equals(doctorName)) {
            return Result.fail(403, "You can only view your own prescriptions");
        }
        return Result.ok(pharmacyService.listPrescriptionsByDoctor(doctorName));
    }

    @PharmacistOnly
    @PostMapping("/prescription/{id}/review")
    public Result<Prescription> reviewPrescription(@PathVariable Integer id,
                                                   @RequestParam String decision,
                                                   @RequestParam(required = false) String reason) {
        return Result.ok(pharmacyService.reviewPrescription(id, decision, reason));
    }

    @PharmacyStaff
    @GetMapping("/prescriptions/all")
    public Result<List<Prescription>> allPrescriptions() {
        return Result.ok(pharmacyService.listAllPrescriptions());
    }

    @GetMapping("/prescriptions/{patientId}")
    public Result<List<Prescription>> patientPrescriptions(@PathVariable Integer patientId,
                                                           @RequestHeader(value = "X-User-Id", required = false) String userId,
                                                           @RequestHeader(value = "X-User-Role", required = false) String role) {
        if (!isStaff(role) && !(isPatient(role) && String.valueOf(patientId).equals(userId))) {
            return Result.fail(403, "You can only view your own prescriptions");
        }
        return Result.ok(pharmacyService.listPrescriptions(patientId));
    }

    @PostMapping("/order")
    @SentinelResource(value = "createOrder", blockHandler = "orderBlockHandler", fallback = "orderFallback")
    public Result<PharmacyOrder> order(@RequestBody OrderRequest request,
                                       @RequestHeader(value = "X-User-Id", required = false) String userId,
                                       @RequestHeader(value = "X-User-Role", required = false) String role) {
        if (request == null || request.getPrescriptionId() == null) {
            return Result.fail(400, "Prescription is required");
        }
        Prescription prescription = pharmacyService.findPrescription(request.getPrescriptionId());
        if (prescription == null) {
            return Result.fail(404, "Prescription not found");
        }
        if (!isAdmin(role) && !(isPatient(role)
                && String.valueOf(prescription.getPatientId()).equals(userId))) {
            return Result.fail(403, "You can only order your own prescription");
        }
        return Result.ok(pharmacyService.createOrder(request));
    }

    public Result<PharmacyOrder> orderBlockHandler(OrderRequest request, String userId, String role, BlockException ex) {
        return Result.fail(429, "Pharmacy is busy. Please try again in a moment.");
    }

    public Result<PharmacyOrder> orderFallback(OrderRequest request, String userId, String role, Throwable ex) {
        if (ex instanceof BizException biz) {
            return Result.fail(biz.getCode(), biz.getMessage());
        }
        return Result.fail(429, "Pharmacy is busy. Please try again in a moment.");
    }

    @GetMapping("/orders/{patientId}")
    public Result<List<PharmacyOrder>> patientOrders(@PathVariable Integer patientId,
                                                     @RequestHeader(value = "X-User-Id", required = false) String userId,
                                                     @RequestHeader(value = "X-User-Role", required = false) String role) {
        if (!isStaff(role) && !(isPatient(role) && String.valueOf(patientId).equals(userId))) {
            return Result.fail(403, "You can only view your own orders");
        }
        return Result.ok(pharmacyService.listOrders(patientId));
    }

    @PharmacyStaff
    @GetMapping("/orders")
    public Result<List<PharmacyOrder>> allOrders() {
        return Result.ok(pharmacyService.listAllOrders());
    }

    @PharmacyStaff
    @PostMapping("/order/{id}/status")
    public Result<PharmacyOrder> updateStatus(@PathVariable Integer id,
                                             @RequestParam("value") String value) {
        return Result.ok(pharmacyService.updateOrderStatus(id, value));
    }

    private static boolean isAdmin(String role) {
        return "ADMIN".equalsIgnoreCase(role);
    }

    private static boolean isStaff(String role) {
        return "ADMIN".equalsIgnoreCase(role) || "PHARMACIST".equalsIgnoreCase(role);
    }

    private static boolean isPatient(String role) {
        return "PATIENT".equalsIgnoreCase(role);
    }
}
