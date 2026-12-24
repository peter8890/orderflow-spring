package com.petergerges.orderflow.dto;

import com.petergerges.orderflow.domain.Order;
import com.petergerges.orderflow.domain.Product;

import java.math.BigDecimal;
import java.util.List;

public class DashboardView {

    private BigDecimal revenue30d = BigDecimal.ZERO;
    private BigDecimal revenuePrev30d = BigDecimal.ZERO;
    private BigDecimal avgOrderValue = BigDecimal.ZERO;
    private int revenueChangePct;
    private long orders30d;
    private long ordersToday;
    private long pendingCount;
    private long lowStockCount;
    private long customerCount;
    private long productCount;
    private List<String> chartLabels = List.of();
    private List<BigDecimal> chartValues = List.of();
    private List<StatusSlice> statusBreakdown = List.of();
    private List<Order> recentOrders = List.of();
    private List<Product> lowStock = List.of();

    public BigDecimal getRevenue30d() { return revenue30d; }
    public void setRevenue30d(BigDecimal v) { this.revenue30d = v; }
    public BigDecimal getRevenuePrev30d() { return revenuePrev30d; }
    public void setRevenuePrev30d(BigDecimal v) { this.revenuePrev30d = v; }
    public BigDecimal getAvgOrderValue() { return avgOrderValue; }
    public void setAvgOrderValue(BigDecimal v) { this.avgOrderValue = v; }
    public int getRevenueChangePct() { return revenueChangePct; }
    public void setRevenueChangePct(int v) { this.revenueChangePct = v; }
    public long getOrders30d() { return orders30d; }
    public void setOrders30d(long v) { this.orders30d = v; }
    public long getOrdersToday() { return ordersToday; }
    public void setOrdersToday(long v) { this.ordersToday = v; }
    public long getPendingCount() { return pendingCount; }
    public void setPendingCount(long v) { this.pendingCount = v; }
    public long getLowStockCount() { return lowStockCount; }
    public void setLowStockCount(long v) { this.lowStockCount = v; }
    public long getCustomerCount() { return customerCount; }
    public void setCustomerCount(long v) { this.customerCount = v; }
    public long getProductCount() { return productCount; }
    public void setProductCount(long v) { this.productCount = v; }
    public List<String> getChartLabels() { return chartLabels; }
    public void setChartLabels(List<String> v) { this.chartLabels = v; }
    public List<BigDecimal> getChartValues() { return chartValues; }
    public void setChartValues(List<BigDecimal> v) { this.chartValues = v; }
    public List<StatusSlice> getStatusBreakdown() { return statusBreakdown; }
    public void setStatusBreakdown(List<StatusSlice> v) { this.statusBreakdown = v; }
    public List<Order> getRecentOrders() { return recentOrders; }
    public void setRecentOrders(List<Order> v) { this.recentOrders = v; }
    public List<Product> getLowStock() { return lowStock; }
    public void setLowStock(List<Product> v) { this.lowStock = v; }

    public BigDecimal getChartTotal() {
        return chartValues.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public java.util.List<String> getStatusLabels() {
        return statusBreakdown.stream().map(StatusSlice::label).toList();
    }

    public java.util.List<Long> getStatusCounts() {
        return statusBreakdown.stream().map(StatusSlice::count).toList();
    }

    public java.util.List<String> getStatusColors() {
        return statusBreakdown.stream().map(StatusSlice::color).toList();
    }
}
