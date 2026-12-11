package com.appointment.gateway.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuditGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        long start = System.currentTimeMillis();
        return chain.filter(exchange).doFinally(signal -> {
            ServerHttpRequest request = exchange.getRequest();
            String ip = request.getHeaders().getFirst("X-Client-IP");
            String userId = String.valueOf(exchange.getAttributes().getOrDefault("AUDIT_USER_ID", "-"));
            String role = String.valueOf(exchange.getAttributes().getOrDefault("AUDIT_ROLE", "-"));
            int status = exchange.getResponse().getStatusCode() == null
                    ? 0
                    : exchange.getResponse().getStatusCode().value();
            AUDIT.info("event=http method={} path={} status={} userId={} role={} ip={} durationMs={}",
                    request.getMethod(),
                    request.getURI().getPath(),
                    status,
                    userId,
                    role,
                    ip == null ? "unknown" : ip,
                    System.currentTimeMillis() - start);
        });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 2;
    }
}
