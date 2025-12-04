package com.example.gateway.aggregation;

import java.util.List;

import com.example.gateway.model.PhoneCallDetails;
import com.example.gateway.model.PhoneOwnerDetails;
import com.example.gateway.model.PhoneUsageResponse;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.AggregationStrategy;
import org.apache.camel.Exchange;
import org.apache.camel.Message;

@ApplicationScoped
public class PhoneDataAggregationStrategy implements AggregationStrategy {

    @Override
    public Exchange aggregate(Exchange oldExchange, Exchange newExchange) {
        if (newExchange == null) {
            return oldExchange;
        }
        PhoneUsageResponse response;
        Exchange target;
        if (oldExchange == null) {
            response = new PhoneUsageResponse();
            target = newExchange;
        }
        else {
            Message oldMessage = oldExchange.getMessage();
            Object body = oldMessage.getBody();
            if (body instanceof PhoneUsageResponse existing) {
                response = existing;
            }
            else {
                response = new PhoneUsageResponse();
            }
            target = oldExchange;
        }
        applyPart(response, newExchange);
        target.getMessage().setBody(response);
        return target;
    }

    private void applyPart(PhoneUsageResponse response, Exchange exchange) {
        Message message = exchange.getMessage();
        Object body = message.getBody();
        if (body instanceof PhoneOwnerDetails owner) {
            response.owner = owner;
        }
        else if (body instanceof List<?> list) {
            List<PhoneCallDetails> calls = message.getBody(List.class);
            response.calls = calls;
        }
    }
}


