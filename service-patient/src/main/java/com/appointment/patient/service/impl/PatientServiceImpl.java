package com.appointment.patient.service.impl;

import com.appointment.common.entity.Patient;
import com.appointment.patient.mapper.PatientMapper;
import com.appointment.patient.service.IPatientService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PatientServiceImpl extends ServiceImpl<PatientMapper, Patient> implements IPatientService {

    @Override
    @Cacheable(value = "patient", key = "#id", unless = "#result == null")
    public Patient findById(Integer id) {
        return hidePassword(baseMapper.selectById(id));
    }

    @Override
    @Cacheable(value = "patients", key = "'all'")
    public List<Patient> findAll() {
        List<Patient> list = baseMapper.selectList(null);
        list.forEach(this::hidePassword);
        return list;
    }

    @Override
    @Cacheable(value = "login", key = "#p0 == null ? '' : #p0.trim().toLowerCase()", unless = "#result == null")
    public Patient findByUsername(String username) {
        String normalized = username == null ? "" : username.trim().toLowerCase(java.util.Locale.ROOT);
        if (normalized.isEmpty()) return null;
        return baseMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Patient>()
                .apply("LOWER(username) = {0}", normalized));
    }

    @Override
    @CacheEvict(value = {"patient", "patients", "login"}, allEntries = true)
    public boolean save(Patient entity) {
        return super.save(entity);
    }

    @Override
    @CacheEvict(value = {"patient", "patients", "login"}, allEntries = true)
    public boolean updateById(Patient entity) {
        return super.updateById(entity);
    }

    private Patient hidePassword(Patient patient) {
        if (patient != null) patient.setPassword(null);
        return patient;
    }
}
