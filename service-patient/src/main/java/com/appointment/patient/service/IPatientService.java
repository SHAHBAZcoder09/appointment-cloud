package com.appointment.patient.service;

import com.appointment.common.entity.Patient;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

public interface IPatientService extends IService<Patient> {
    Patient findById(Integer id);
    Patient findByUsername(String username);
    List<Patient> findAll();
}
