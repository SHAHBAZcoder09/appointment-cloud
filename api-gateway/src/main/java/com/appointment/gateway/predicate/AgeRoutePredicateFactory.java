package com.appointment.gateway.predicate;

import org.springframework.cloud.gateway.handler.predicate.AbstractRoutePredicateFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.List;
import java.util.function.Predicate;

@Component
public class AgeRoutePredicateFactory
        extends AbstractRoutePredicateFactory<AgeRoutePredicateFactory.Config> {

    public AgeRoutePredicateFactory() {
        super(Config.class);
    }

    @Override
    public Predicate<ServerWebExchange> apply(Config config) {
        return exchange -> {
            String age = exchange.getRequest().getQueryParams().getFirst("age");
            if (age == null) {
                return false;
            }
            try {
                int value = Integer.parseInt(age.trim());
                return value >= config.getMin() && value <= config.getMax();
            } catch (NumberFormatException ex) {
                return false;
            }
        };
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return List.of("min", "max");
    }

    public static class Config {
        private int min;
        private int max;

        public int getMin() {
            return min;
        }

        public void setMin(int min) {
            this.min = min;
        }

        public int getMax() {
            return max;
        }

        public void setMax(int max) {
            this.max = max;
        }
    }
}
