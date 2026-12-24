package com.petergerges.orderflow.dto;

import com.petergerges.orderflow.domain.Order;

import java.util.List;
import java.util.Map;

public class OrdersPage {

    private List<Order> orders = List.of();
    private String query;
    private String status;
    private int page = 1;
    private int totalPages = 1;
    private long totalCount;
    private Map<String, Long> countsByStatus = Map.of();

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> v) { this.orders = v; }
    public String getQuery() { return query; }
    public void setQuery(String v) { this.query = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public int getPage() { return page; }
    public void setPage(int v) { this.page = v; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int v) { this.totalPages = v; }
    public long getTotalCount() { return totalCount; }
    public void setTotalCount(long v) { this.totalCount = v; }
    public Map<String, Long> getCountsByStatus() { return countsByStatus; }
    public void setCountsByStatus(Map<String, Long> v) { this.countsByStatus = v; }

    public long getTotalAllStatuses() {
        return countsByStatus.values().stream().mapToLong(Long::longValue).sum();
    }
}
