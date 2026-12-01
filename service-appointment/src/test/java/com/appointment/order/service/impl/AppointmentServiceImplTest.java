package com.appointment.order.service.impl;

import com.appointment.common.entity.Appointment;
import com.appointment.common.entity.DoctorSchedule;
import com.appointment.common.entity.Patient;
import com.appointment.common.entity.Result;
import com.appointment.order.client.PatientClient;
import com.appointment.order.client.ScheduleClient;
import com.appointment.order.mapper.AppointmentMapper;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AppointmentServiceImplTest {

    private final AppointmentMapper mapper = mock(AppointmentMapper.class);
    private final PatientClient patientClient = mock(PatientClient.class);
    private final ScheduleClient scheduleClient = mock(ScheduleClient.class);
    private final AppointmentServiceImpl service = new AppointmentServiceImpl();

    AppointmentServiceImplTest() {
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "patientClient", patientClient);
        ReflectionTestUtils.setField(service, "scheduleClient", scheduleClient);
    }

    @Test
    void bookReturnsAppointmentWhenSlotIsAvailable() {
        Patient patient = new Patient();
        patient.setId(1);
        patient.setName("Sara");
        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setId(2);
        schedule.setDoctorName("Dr. Malik");

        when(patientClient.findById(1)).thenReturn(Result.ok(patient));
        when(mapper.selectCount(any())).thenReturn(0L);
        when(scheduleClient.deduct(2)).thenReturn(Result.ok(schedule));
        when(mapper.insert(any(Appointment.class))).thenReturn(1);

        Appointment appointment = service.book(1, 2);

        assertEquals("BOOKED", appointment.getStatus());
        assertNotNull(appointment.getAppointmentNo());
        assertTrue(appointment.getAppointmentNo().startsWith("APT"));
        assertEquals(patient, appointment.getPatient());
        assertEquals(schedule, appointment.getSchedule());
        verify(mapper).insert(any(Appointment.class));
    }

    @Test
    void bookReleasesQuotaWhenInsertFails() {
        Patient patient = new Patient();
        patient.setId(1);
        DoctorSchedule schedule = new DoctorSchedule();
        schedule.setId(2);

        when(patientClient.findById(1)).thenReturn(Result.ok(patient));
        when(mapper.selectCount(any())).thenReturn(0L);
        when(scheduleClient.deduct(2)).thenReturn(Result.ok(schedule));
        when(mapper.insert(any(Appointment.class))).thenThrow(new RuntimeException("db down"));

        assertThrows(RuntimeException.class, () -> service.book(1, 2));

        verify(scheduleClient).release(2);
    }
}
