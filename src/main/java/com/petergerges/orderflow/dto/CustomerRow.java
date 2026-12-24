package com.petergerges.orderflow.dto;

import com.petergerges.orderflow.domain.Customer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CustomerRow {

    private final Customer customer;
    private final long orderCount;
    private final BigDecimal totalSpent;
    private final LocalDateTime lastOrderAt;

    public CustomerRow(Customer customer, long orderCount, BigDecimal totalSpent, LocalDateTime lastOrderAt) {
        this.customer = customer;
        this.orderCount = orderCount;
        this.totalSpent = totalSpent;
        this.lastOrderAt = lastOrderAt;
    }

    public Customer getCustomer() { return customer; }
    public long getOrderCount() { return orderCount; }
    public BigDecimal getTotalSpent() { return totalSpent; }
    public LocalDateTime getLastOrderAt() { return lastOrderAt; }
}
