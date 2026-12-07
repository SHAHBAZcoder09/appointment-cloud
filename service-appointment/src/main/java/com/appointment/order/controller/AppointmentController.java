package com.appointment.order.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.appointment.common.entity.Appointment;
import com.appointment.common.entity.Result;
import com.appointment.common.exception.BizException;
import com.appointment.order.client.PatientClient;
import com.appointment.order.service.IAppointmentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    @Resource
    private IAppointmentService appointmentService;

    @Resource
    private PatientClient patientClient;

    @RequestMapping(value = "/book/{patientId}/{scheduleId}", method = {RequestMethod.GET, RequestMethod.POST})
    @SentinelResource(value = "bookAppointment", blockHandler = "bookBlockHandler", fallback = "bookFallback")
    public Result<Appointment> book(@PathVariable Integer patientId, @PathVariable Integer scheduleId,
                                    @RequestHeader(value = "X-User-Id", required = false) String userId,
                                    @RequestHeader(value = "X-User-Role", required = false) String role) {
        if (!isAdmin(role) && !(isPatient(role) && String.valueOf(patientId).equals(userId))) {
            return Result.fail(403, "You can only book for your own account");
        }
        return Result.ok(appointmentService.book(patientId, scheduleId));
    }

    public Result<Appointment> bookBlockHandler(Integer patientId, Integer scheduleId,
                                               String userId, String role, BlockException ex) {
        return Result.fail(429, "Too many booking requests! Blocked by Sentinel rate limiter.");
    }

    public Result<Appointment> bookFallback(Integer patientId, Integer scheduleId,
                                           String userId, String role, Throwable ex) {
        if (ex instanceof BizException biz) {
            return Result.fail(biz.getCode(), biz.getMessage());
        }
        return Result.fail(503, "Booking service temporarily unavailable (Sentinel fallback): " + ex.getMessage());
    }

    @RequestMapping(value = "/cancel/{id}", method = {RequestMethod.GET, RequestMethod.POST})
    public Result<Appointment> cancel(@PathVariable Integer id,
                                      @RequestHeader(value = "X-User-Id", required = false) String userId,
                                      @RequestHeader(value = "X-User-Role", required = false) String role) {
        Appointment appointment = appointmentService.findById(id);
        if (!isAdmin(role) && !(isPatient(role) && String.valueOf(appointment.getPatientId()).equals(userId))) {
            return Result.fail(403, "You can only cancel your own appointment");
        }
        return Result.ok(appointmentService.cancel(id));
    }

    @GetMapping("/find/{id}")
    public Result<Appointment> findById(@PathVariable Integer id,
                                        @RequestHeader(value = "X-User-Id", required = false) String userId,
                                        @RequestHeader(value = "X-User-Role", required = false) String role,
                                        @RequestHeader(value = "X-Display-Name", required = false) String displayName) {
        Appointment appointment = appointmentService.findById(id);
        if (role != null) {
            boolean admin = isAdmin(role);
            boolean owner = isPatient(role) && String.valueOf(appointment.getPatientId()).equals(userId);
            boolean doctor = "DOCTOR".equalsIgnoreCase(role)
                    && appointment.getSchedule() != null
                    && displayName != null
                    && displayName.equals(appointment.getSchedule().getDoctorName());
            if (!admin && !owner && !doctor) {
                return Result.fail(403, "You can only view your own appointment");
            }
        }
        return Result.ok(appointment);
    }

    @PostMapping("/{id}/complete")
    public Result<Appointment> complete(@PathVariable Integer id,
                                        @RequestHeader(value = "X-User-Role", required = false) String role,
                                        @RequestHeader(value = "X-Display-Name", required = false) String doctorName) {
        if (!isAdmin(role) && !"DOCTOR".equalsIgnoreCase(role)) {
            return Result.fail(403, "Only a doctor can complete a visit");
        }
        return Result.ok(appointmentService.complete(id, role, doctorName));
    }

    @GetMapping("/list/{patientId}")
    public Result<List<Appointment>> listByPatient(@PathVariable Integer patientId,
                                                   @RequestHeader(value = "X-User-Id", required = false) String userId,
                                                   @RequestHeader(value = "X-User-Role", required = false) String role) {
        if (!isAdmin(role) && !(isPatient(role) && String.valueOf(patientId).equals(userId))) {
            return Result.fail(403, "You can only view your own appointments");
        }
        return Result.ok(appointmentService.findByPatientId(patientId));
    }

    @GetMapping("/findAll")
    public Result<List<Appointment>> findAll(@RequestHeader(value = "X-User-Role", required = false) String role,
                                             @RequestHeader(value = "X-Display-Name", required = false) String displayName) {
        if (isAdmin(role)) {
            return Result.ok(appointmentService.findAllAggregated());
        }
        if ("DOCTOR".equalsIgnoreCase(role) && displayName != null) {
            List<Appointment> own = appointmentService.findAllAggregated().stream()
                    .filter(a -> a.getSchedule() != null && displayName.equals(a.getSchedule().getDoctorName()))
                    .toList();
            return Result.ok(own);
        }
        return Result.fail(403, "Clinic staff access only");
    }

    @GetMapping("/lb/port")
    public Result<Integer> lbPort() {
        return patientClient.getPort();
    }

    @GetMapping("/degrade/{fail}")
    @SentinelResource(value = "degradeDemo", fallback = "degradeFallback")
    public Result<String> degrade(@PathVariable Boolean fail) {
        if (Boolean.TRUE.equals(fail)) {
            throw new RuntimeException("Simulated downstream error");
        }
        return Result.ok("Service is healthy");
    }

    public Result<String> degradeFallback(Boolean fail, Throwable ex) {
        return Result.fail(503, "Circuit breaker fallback triggered!");
    }

    private static boolean isAdmin(String role) {
        return "ADMIN".equalsIgnoreCase(role);
    }

    private static boolean isPatient(String role) {
        return "PATIENT".equalsIgnoreCase(role);
    }
}
