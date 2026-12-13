package com.client.client.controller;

import com.client.client.dto.Dto;
import com.client.client.service.Service;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@RestController
class Controller {
    private static final String CLIENTS = "/api/clients";
    private final Service service;
    private final byte[] lookupToken;

    Controller(Service service, @Value("${client.lookup-token}") String lookupToken) {
        this.service = service;
        this.lookupToken = lookupToken.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping(CLIENTS)
    @ResponseStatus(HttpStatus.CREATED)
    Dto.Created create(@Valid @RequestBody Dto.Create request,
                       @AuthenticationPrincipal OAuth2AuthenticatedPrincipal principal) {
        return service.create(request, Long.parseLong(principal.getName()));
    }

    @GetMapping(CLIENTS)
    List<Dto.Details> list() {
        return service.list();
    }

    @GetMapping(CLIENTS + "/{id}")
    Dto.Details get(@PathVariable long id) {
        return service.get(id);
    }

    @RequestMapping(path = "/internal/clients/{id}", method = RequestMethod.HEAD)
    ResponseEntity<Void> exists(@PathVariable long id,
                                @RequestHeader(value = "X-Client-Lookup-Token", defaultValue = "") String token) {
        if (lookupToken.length == 0 || !MessageDigest.isEqual(lookupToken, token.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return service.exists(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
