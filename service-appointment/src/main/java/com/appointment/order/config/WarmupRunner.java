package com.appointment.order.config;

import com.appointment.order.client.PatientClient;
import com.appointment.order.client.ScheduleClient;
import jakarta.annotation.Resource;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Resolves the Nacos instances for the Feign clients during startup, so the
 * first page load does not wait for service discovery.
 */
@Component
public class WarmupRunner implements ApplicationRunner {

    @Resource
    private PatientClient patientClient;

    @Resource
    private ScheduleClient scheduleClient;

    @Override
    public void run(ApplicationArguments args) {
        try {
            patientClient.findAll();
        } catch (Exception ignored) {
            // The service can still start if another service is briefly unavailable.
        }
        try {
            scheduleClient.findAll();
        } catch (Exception ignored) {
            // Same here.
        }
    }
}
