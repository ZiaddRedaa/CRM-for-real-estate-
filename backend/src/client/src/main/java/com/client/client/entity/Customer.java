package com.client.client.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity(name = "Client")
@Table(name = "clients")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 30)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PropertyType propertyType;

    @Column(name = "min_budget", nullable = false)
    private BigDecimal minBudget;

    @Column(name = "max_budget", nullable = false)
    private BigDecimal maxBudget;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(nullable = false, updatable = false)
    private long createdBy;

    protected Customer() {}

    public Customer(String name, String phone, PropertyType propertyType, BigDecimal minBudget,
                    BigDecimal maxBudget, String address, long agentId) {
        this.name = name.strip();
        this.phone = phone.strip();
        this.propertyType = propertyType;
        this.minBudget = minBudget;
        this.maxBudget = maxBudget;
        this.address = address.strip();
        this.createdBy = agentId;
    }

    public Long getId() {
         return id; 
        }
    public String getName() { 
        return name; 

    }
    public String getPhone() {
         return phone; 
        }
    public PropertyType getPropertyType() { 
        return propertyType; 
    }
    public BigDecimal getMinBudget() {
         return minBudget; }
    public BigDecimal getMaxBudget() { 
        return maxBudget;

     }
    public String getAddress() {
         return address;
         }
    public long getCreatedBy() { 
        return createdBy; 
    }
}
