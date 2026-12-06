package com.appointment.patient.config;

import com.appointment.common.entity.Patient;
import com.appointment.patient.service.IPatientService;
import com.appointment.patient.util.PasswordUtil;
import jakarta.annotation.Resource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Replaces legacy plain-text passwords with PBKDF2 hashes at startup.
 * The original password still works because the hash is derived from it.
 */
@Component
public class PasswordMigrationRunner implements ApplicationRunner {

    @Resource
    private IPatientService patientService;

    @Override
    public void run(ApplicationArguments args) {
        List<Patient> patients = patientService.list();
        for (Patient patient : patients) {
            if (patient.getPassword() != null && PasswordUtil.needsUpgrade(patient.getPassword())) {
                patient.setPassword(PasswordUtil.hash(patient.getPassword()));
                patientService.updateById(patient);
            }
        }
    }
}
