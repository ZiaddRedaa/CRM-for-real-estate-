package com.client.client.dto;

import com.client.client.entity.Customer;
import com.client.client.entity.DealStatus;
import com.client.client.entity.PropertyType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class Dto {
    private Dto() {}

    public record Create(
        @NotBlank
        @Size(max = 100)
        String name,
        @NotBlank
        @Size(max = 30)
        String phone,
        @NotNull 
        PropertyType propertyType,
        @NotNull 
        @DecimalMin("0") 
        @Digits(integer = 17, fraction = 2) 
        BigDecimal minBudget,
        @NotNull 
        @DecimalMin("0") 
        @Digits(integer = 17, fraction = 2) 
        BigDecimal maxBudget,
        @NotBlank 
        @Size(max = 500) 
        String address
    ) {}

    public record Created(long id) {}

    public record Details(long id, String name, String phone, PropertyType propertyType,
                          BigDecimal minBudget, BigDecimal maxBudget, String address,
                          long createdBy, DealStatus dealStatus) {
        public static Details from(Customer client, DealStatus dealStatus) {
            return new Details(client.getId(), client.getName(), client.getPhone(), client.getPropertyType(),
                client.getMinBudget(), client.getMaxBudget(), client.getAddress(), client.getCreatedBy(), dealStatus);
        }
    }
}
