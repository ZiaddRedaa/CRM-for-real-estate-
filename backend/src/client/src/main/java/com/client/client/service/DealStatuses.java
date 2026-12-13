package com.client.client.service;

import com.client.client.entity.DealStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@Component
class DealStatuses {
    private final RestClient deals;

    DealStatuses(RestClient.Builder builder, @Value("${client.deal.base-url}") String baseUrl) {
        this.deals = builder.clone().baseUrl(baseUrl).build();
    }

    Map<Long, Deal> latestDeals(Long clientId) {
        String path = clientId == null ? "/deals" : "/deals?clientId=" + clientId;
        Deal[] attempts;
        try {
            attempts = deals.get().uri(path).retrieve().body(Deal[].class);
        } catch (RestClientException failure) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Deal service unavailable", failure);
        }
        if (attempts == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Deal service returned no data");
        }

        Map<Long, Deal> latest = new HashMap<>();
        for (Deal attempt : attempts) {
            if (attempt == null || attempt.id() <= 0 || attempt.clientId() <= 0 || attempt.stage() == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Deal service returned invalid data");
            }
            Deal previous = latest.get(attempt.clientId());
            if (previous == null || attempt.id() >= previous.id()) {
                latest.put(attempt.clientId(), attempt);
            }
        }
        return latest;
    }

    static DealStatus statusOf(Deal deal) {
        if (deal == null) {
            return DealStatus.NOT_STARTED;
        }
        return switch (deal.stage()) {
            case CLOSED -> DealStatus.SUCCEEDED;
            case LOST -> DealStatus.FAILED;
            case INQUIRY, VIEWING, NEGOTIATION, CONTRACT -> DealStatus.IN_PROGRESS;
        };
    }

    record Deal(long id, long clientId, Stage stage) {}

    private enum Stage {
        INQUIRY, VIEWING, NEGOTIATION, CONTRACT, CLOSED, LOST
    }
}
