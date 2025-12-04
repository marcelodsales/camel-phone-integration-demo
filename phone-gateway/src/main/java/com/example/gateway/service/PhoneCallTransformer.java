package com.example.gateway.service;

import com.example.gateway.model.PhoneCallDetails;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.Exchange;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@ApplicationScoped
public class PhoneCallTransformer {

    public void transform(Exchange exchange) {
        List<PhoneCallDetails> calls = exchange.getMessage().getBody(List.class);
        if (calls != null) {
            calls.forEach(call -> {
                if (call.cost != null) {
                    call.cost = call.cost.setScale(2, RoundingMode.UP);
                }
            });
        }
        exchange.getMessage().setBody(calls);
    }
}


