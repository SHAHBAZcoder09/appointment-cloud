package com.appointment.patient.controller;

import com.appointment.common.entity.Patient;
import com.appointment.common.entity.Result;
import com.appointment.patient.service.IPatientService;
import com.appointment.patient.util.JwtUtil;
import com.appointment.patient.util.PasswordUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/patient")
public class PatientController {

    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");

    @Resource
    private IPatientService patientService;

    @Resource
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<Object> login(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String username = body.get("username");
        String password = body.get("password");
        Patient p = patientService.findByUsername(username);
        if (p == null || !PasswordUtil.matches(password, p.getPassword())) {
            AUDIT.info("event=login result=failure username={} ip={}", username, clientIp(request));
            return Result.fail(401, "Invalid username or password");
        }
        if (PasswordUtil.needsUpgrade(p.getPassword())) {
            p.setPassword(PasswordUtil.hash(password));
            patientService.updateById(p);
        }
        String token = jwtUtil.createToken(p.getId(), p.getUsername(), p.getRole(), p.getName());
        AUDIT.info("event=login result=success username={} userId={} role={} ip={}",
                p.getUsername(), p.getId(), p.getRole(), clientIp(request));
        p.setPassword(null);
        Map<String, Object> res = new HashMap<>();
        res.put("token", token);
        res.put("patient", p);
        return Result.ok(res);
    }

    @PostMapping("/register")
    public Result<Patient> register(@RequestBody Patient patient) {
        String username = patient.getUsername() == null ? "" : patient.getUsername().trim();
        if (username.isEmpty() || patient.getPassword() == null || patient.getName() == null) {
            return Result.fail(400, "Username, password, and name are required");
        }
        patient.setUsername(username);
        String policyError = PasswordUtil.validate(patient.getPassword());
        if (policyError != null) {
            return Result.fail(400, policyError);
        }
        Long exists = patientService.count(new LambdaQueryWrapper<Patient>()
                .apply("LOWER(username) = {0}", username.toLowerCase(java.util.Locale.ROOT)));
        if (exists > 0) {
            return Result.fail(400, "Username already exists");
        }
        patient.setId(null);
        patient.setRole("PATIENT");
        patient.setPassword(PasswordUtil.hash(patient.getPassword()));
        patientService.save(patient);
        patient.setPassword(null);
        return Result.ok(patient);
    }

    @GetMapping("/find/{id}")
    public Result<Patient> findById(@PathVariable Integer id,
                                   @RequestHeader(value = "X-User-Id", required = false) String userId,
                                   @RequestHeader(value = "X-User-Role", required = false) String role) {
        if (role != null && !"ADMIN".equalsIgnoreCase(role)
                && !("PATIENT".equalsIgnoreCase(role) && String.valueOf(id).equals(userId))) {
            return Result.fail(403, "You can only view your own account");
        }
        return Result.ok(patientService.findById(id));
    }

    @GetMapping("/findAll")
    public Result<List<Patient>> findAll(@RequestHeader(value = "X-User-Role", required = false) String role) {
        if (role != null && !"ADMIN".equalsIgnoreCase(role)) {
            return Result.fail(403, "Admin access only");
        }
        return Result.ok(patientService.findAll());
    }
    @GetMapping("/port")
    public Result<Integer> port(@Value("${server.port}") int port) {
        return Result.ok(port);
    }

    private static String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Client-IP");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        }
        return ip == null ? "unknown" : ip;
    }
}
