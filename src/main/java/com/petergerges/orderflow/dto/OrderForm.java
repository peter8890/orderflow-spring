package com.petergerges.orderflow.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderForm {

    private Long customerId;
    private String notes;
    private BigDecimal shippingFee = new BigDecimal("75");
    private List<OrderLineForm> items = new ArrayList<>();

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public BigDecimal getShippingFee() { return shippingFee; }
    public void setShippingFee(BigDecimal shippingFee) { this.shippingFee = shippingFee; }
    public List<OrderLineForm> getItems() { return items; }
    public void setItems(List<OrderLineForm> items) { this.items = items; }
}
