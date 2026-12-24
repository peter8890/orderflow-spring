package com.petergerges.orderflow.service;

import com.petergerges.orderflow.domain.Order;
import com.petergerges.orderflow.domain.OrderStatus;
import com.petergerges.orderflow.domain.Product;
import com.petergerges.orderflow.dto.DashboardView;
import com.petergerges.orderflow.dto.StatusSlice;
import com.petergerges.orderflow.repo.CustomerRepository;
import com.petergerges.orderflow.repo.OrderRepository;
import com.petergerges.orderflow.repo.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final Map<OrderStatus, String> COLORS = new EnumMap<>(Map.of(
            OrderStatus.PENDING, "#f59e0b",
            OrderStatus.CONFIRMED, "#3b82f6",
            OrderStatus.SHIPPED, "#6366f1",
            OrderStatus.DELIVERED, "#16a34a",
            OrderStatus.CANCELLED, "#ef4444"));

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public DashboardService(OrderRepository orderRepository,
                            ProductRepository productRepository,
                            CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    public DashboardView build() {
        List<Order> all = orderRepository.findAll();
        LocalDate today = LocalDate.now();
        LocalDate from = today.minusDays(29);
        LocalDate prevFrom = from.minusDays(30);

        List<Order> current = all.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .filter(o -> !o.getCreatedAt().toLocalDate().isBefore(from))
                .toList();

        List<Order> previous = all.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .filter(o -> {
                    LocalDate d = o.getCreatedAt().toLocalDate();
                    return !d.isBefore(prevFrom) && d.isBefore(from);
                })
                .toList();

        DashboardView view = new DashboardView();
        BigDecimal revenue = current.stream().map(Order::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal previousRevenue = previous.stream().map(Order::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        view.setRevenue30d(revenue);
        view.setRevenuePrev30d(previousRevenue);
        if (previousRevenue.signum() > 0) {
            view.setRevenueChangePct(revenue.subtract(previousRevenue)
                    .divide(previousRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .intValue());
        }
        view.setOrders30d(current.size());
        view.setOrdersToday(all.stream().filter(o -> o.getCreatedAt().toLocalDate().equals(today)).count());
        view.setPendingCount(all.stream().filter(o -> o.getStatus() == OrderStatus.PENDING
                || o.getStatus() == OrderStatus.CONFIRMED).count());
        view.setAvgOrderValue(current.isEmpty() ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(current.size()), 0, RoundingMode.HALF_UP));
        view.setCustomerCount(customerRepository.count());
        view.setProductCount(productRepository.count());

        List<Product> lowStock = productRepository.findLowStock();
        view.setLowStock(lowStock);
        view.setLowStockCount(lowStock.size());
        view.setRecentOrders(orderRepository.findTop5ByOrderByCreatedAtDesc());

        List<String> labels = new ArrayList<>();
        List<BigDecimal> values = new ArrayList<>();
        for (int i = 13; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            labels.add(String.format("%02d/%02d", day.getDayOfMonth(), day.getMonthValue()));
            BigDecimal total = all.stream()
                    .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                    .filter(o -> o.getCreatedAt().toLocalDate().equals(day))
                    .map(Order::getTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            values.add(total);
        }
        view.setChartLabels(labels);
        view.setChartValues(values);

        List<StatusSlice> slices = new ArrayList<>();
        for (OrderStatus status : OrderStatus.values()) {
            long count = all.stream().filter(o -> o.getStatus() == status).count();
            if (count > 0) {
                slices.add(new StatusSlice(status.getArabicLabel(), count, COLORS.get(status)));
            }
        }
        view.setStatusBreakdown(slices);

        return view;
    }
}
