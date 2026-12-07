package com.appointment.patient.service.impl;

import com.appointment.common.entity.Patient;
import com.appointment.patient.mapper.PatientMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PatientServiceImplTest {

    private final PatientMapper patientMapper = mock(PatientMapper.class);
    private final PatientServiceImpl service = new PatientServiceImpl();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "baseMapper", patientMapper);
    }

    @Test
    void findsUsernameIgnoringCaseAndSpaces() {
        Patient patient = new Patient();
        patient.setId(1);
        patient.setUsername("Denji");
        when(patientMapper.selectOne(any())).thenReturn(patient);

        Patient result = service.findByUsername("  deNJI  ");

        assertSame(patient, result);
        ArgumentCaptor<Wrapper<Patient>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(patientMapper).selectOne(captor.capture());
        LambdaQueryWrapper<Patient> wrapper = (LambdaQueryWrapper<Patient>) captor.getValue();
        assertTrue(wrapper.getCustomSqlSegment().toLowerCase().contains("lower(username)"));
        assertTrue(wrapper.getParamNameValuePairs().containsValue("denji"));
    }

    @Test
    void blankUsernameDoesNotQuery() {
        assertNull(service.findByUsername("   "));
        verifyNoInteractions(patientMapper);
    }
}
