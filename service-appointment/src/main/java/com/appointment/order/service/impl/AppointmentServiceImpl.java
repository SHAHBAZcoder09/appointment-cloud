package com.appointment.order.service.impl;

import com.appointment.common.entity.*;
import com.appointment.common.exception.BizException;
import com.appointment.order.client.PatientClient;
import com.appointment.order.client.ScheduleClient;
import com.appointment.order.mapper.AppointmentMapper;
import com.appointment.order.service.IAppointmentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment> implements IAppointmentService {

    @Resource
    private PatientClient patientClient;

    @Resource
    private ScheduleClient scheduleClient;

    @Override
    @CacheEvict(value = {"appointments", "appointment"}, allEntries = true)
    public Appointment book(Integer patientId, Integer scheduleId) {
        Result<Patient> patientRes = patientClient.findById(patientId);
        if (patientRes == null || patientRes.getData() == null) {
            throw new BizException(404, "Patient not found");
        }

        Long existing = baseMapper.selectCount(new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getPatientId, patientId)
                .eq(Appointment::getScheduleId, scheduleId)
                .eq(Appointment::getStatus, "BOOKED"));
        if (existing > 0) {
            throw new BizException(400, "You already have an active booking for this schedule");
        }

        Result<DoctorSchedule> deductRes = scheduleClient.deduct(scheduleId);
        if (deductRes == null || deductRes.getCode() != 200 || deductRes.getData() == null) {
            throw new BizException(400, deductRes != null ? deductRes.getMessage() : "No available slots");
        }

        Appointment apt = new Appointment();
        apt.setAppointmentNo("APT" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase());
        apt.setPatientId(patientId);
        apt.setScheduleId(scheduleId);
        apt.setStatus("BOOKED");
        apt.setCreateTime(LocalDateTime.now());
        try {
            baseMapper.insert(apt);
        } catch (RuntimeException e) {
            releaseQuotaQuietly(scheduleId);
            throw e;
        }

        apt.setPatient(patientRes.getData());
        apt.setSchedule(deductRes.getData());
        return apt;
    }

    private void releaseQuotaQuietly(Integer scheduleId) {
        try {
            scheduleClient.release(scheduleId);
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    @CacheEvict(value = {"appointments", "appointment"}, allEntries = true)
    public Appointment cancel(Integer appointmentId) {
        Appointment apt = baseMapper.selectById(appointmentId);
        if (apt == null) {
            throw new BizException(404, "Appointment not found");
        }
        if (!"BOOKED".equals(apt.getStatus())) {
            throw new BizException(400, "Only BOOKED appointments can be cancelled");
        }
        apt.setStatus("CANCELLED");
        baseMapper.updateById(apt);
        scheduleClient.release(apt.getScheduleId());

        Result<Patient> pRes = patientClient.findById(apt.getPatientId());
        Result<DoctorSchedule> sRes = scheduleClient.findById(apt.getScheduleId());
        if (pRes != null) apt.setPatient(pRes.getData());
        if (sRes != null) apt.setSchedule(sRes.getData());
        return apt;
    }

    @Override
    @CacheEvict(value = {"appointments", "appointment"}, allEntries = true)
    public Appointment complete(Integer appointmentId, String role, String doctorName) {
        Appointment apt = baseMapper.selectById(appointmentId);
        if (apt == null) {
            throw new BizException(404, "Appointment not found");
        }
        if ("CANCELLED".equals(apt.getStatus())) {
            throw new BizException(400, "Cancelled appointments cannot be completed");
        }
        if (!"ADMIN".equalsIgnoreCase(role)) {
            Result<DoctorSchedule> schedule = scheduleClient.findById(apt.getScheduleId());
            String actualDoctor = schedule != null && schedule.getData() != null
                    ? schedule.getData().getDoctorName() : null;
            if (actualDoctor == null || doctorName == null || !actualDoctor.equals(doctorName)) {
                throw new BizException(403, "You can only complete your own appointments");
            }
        }
        if ("COMPLETED".equals(apt.getStatus())) {
            return enrichOne(apt);
        }
        apt.setStatus("COMPLETED");
        baseMapper.updateById(apt);
        return enrichOne(apt);
    }

    @Override
    @Cacheable(value = "appointment", key = "#p0")
    public Appointment findById(Integer appointmentId) {
        Appointment apt = baseMapper.selectById(appointmentId);
        if (apt == null) {
            throw new BizException(404, "Appointment not found");
        }
        return enrichOne(apt);
    }

    private Appointment enrichOne(Appointment apt) {
        Result<Patient> patient = patientClient.findById(apt.getPatientId());
        Result<DoctorSchedule> schedule = scheduleClient.findById(apt.getScheduleId());
        if (patient != null) apt.setPatient(patient.getData());
        if (schedule != null) apt.setSchedule(schedule.getData());
        return apt;
    }

    @Override
    @Cacheable(value = "appointments", key = "'patient:' + #p0")
    public List<Appointment> findByPatientId(Integer patientId) {
        List<Appointment> list = baseMapper.selectList(
                new LambdaQueryWrapper<Appointment>().eq(Appointment::getPatientId, patientId)
                        .orderByDesc(Appointment::getId));
        return enrich(list);
    }

    @Override
    @Cacheable(value = "appointments", key = "'all'")
    public List<Appointment> findAllAggregated() {
        List<Appointment> list = baseMapper.selectList(
                new LambdaQueryWrapper<Appointment>().orderByDesc(Appointment::getId));
        return enrich(list);
    }

    private List<Appointment> enrich(List<Appointment> list) {
        if (list.isEmpty()) return list;
        Map<Integer, Patient> patients = index(patientClient.findAll(), Patient::getId);
        Map<Integer, DoctorSchedule> schedules = index(scheduleClient.findAll(), DoctorSchedule::getId);
        for (Appointment apt : list) {
            apt.setPatient(patients.get(apt.getPatientId()));
            apt.setSchedule(schedules.get(apt.getScheduleId()));
        }
        return list;
    }

    private static <T> Map<Integer, T> index(Result<List<T>> res, Function<T, Integer> id) {
        if (res == null || res.getData() == null) return Map.of();
        return res.getData().stream().collect(Collectors.toMap(id, t -> t, (a, b) -> a));
    }
}
