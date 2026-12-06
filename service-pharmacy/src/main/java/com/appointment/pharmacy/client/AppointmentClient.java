package com.appointment.pharmacy.client;

import com.appointment.common.entity.Appointment;
import com.appointment.common.entity.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "service-appointment")
public interface AppointmentClient {

    @GetMapping("/appointment/find/{id}")
    Result<Appointment> findById(@PathVariable("id") Integer id);
}
