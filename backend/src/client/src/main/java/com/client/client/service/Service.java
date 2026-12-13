package com.client.client.service;

import com.client.client.dto.Dto;
import com.client.client.entity.Customer;
import com.client.client.repo.Repository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@org.springframework.stereotype.Service
public class Service {
    private final Repository clients;
    private final DealStatuses deals;

    Service(Repository clients, DealStatuses deals) {
        this.clients = clients;
        this.deals = deals;
    }

    public Dto.Created create(Dto.Create request, long agentId) {
        if (request.minBudget().compareTo(request.maxBudget()) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "minBudget must not exceed maxBudget");
        }
        Customer client = clients.save(new Customer(request.name(), request.phone(), request.propertyType(),
            request.minBudget(), request.maxBudget(), request.address(), agentId));
        return new Dto.Created(client.getId());
    }

    public List<Dto.Details> list() {
        List<Customer> records = clients.findAll(Sort.by("id"));
        if (records.isEmpty()) {
            return List.of();
        }
        var latestDeals = deals.latestDeals(null);
        return records.stream()
            .map(client -> Dto.Details.from(client, DealStatuses.statusOf(latestDeals.get(client.getId()))))
            .toList();
    }

    public Dto.Details get(long id) {
        Customer client = clients.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));
        return Dto.Details.from(client, DealStatuses.statusOf(deals.latestDeals(id).get(id)));
    }

    public boolean exists(long id) {
        return clients.existsById(id);
    }
}
