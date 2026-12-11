package com.appointment.order;

import com.appointment.common.config.CacheConfig;
import com.appointment.order.config.RandomLoadBalancerConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableCaching
@Import(CacheConfig.class)
@LoadBalancerClient(name = "service-patient", configuration = RandomLoadBalancerConfig.class)
@MapperScan("com.appointment.order.mapper")
public class AppointmentApplication {
    public static void main(String[] args) {
        System.setProperty("csp.sentinel.app.name", "service-appointment");
        if (System.getProperty("csp.sentinel.dashboard.server") == null) {
            System.setProperty("csp.sentinel.dashboard.server",
                    System.getenv().getOrDefault("SENTINEL_DASHBOARD", "sentinel:8858"));
        }
        SpringApplication.run(AppointmentApplication.class, args);
    }
}
