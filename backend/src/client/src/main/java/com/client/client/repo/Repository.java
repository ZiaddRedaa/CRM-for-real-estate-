package com.client.client.repo;

import com.client.client.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Repository extends JpaRepository<Customer, Long> {}
