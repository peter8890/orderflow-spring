package com.petergerges.orderflow.service;

import com.petergerges.orderflow.domain.*;
import com.petergerges.orderflow.dto.OrderForm;
import com.petergerges.orderflow.dto.OrderLineForm;
import com.petergerges.orderflow.dto.OrdersPage;
import com.petergerges.orderflow.repo.CustomerRepository;
import com.petergerges.orderflow.repo.OrderRepository;
import com.petergerges.orderflow.repo.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {

    private static final int PAGE_SIZE = 10;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public OrdersPage search(String query, String status, int page) {
        Specification<Order> spec = (root, cq, cb) -> cb.conjunction();

        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim().toLowerCase() + "%";
            spec = spec.and((root, cq, cb) -> cb.or(
                    cb.like(cb.lower(root.get("orderNumber")), like),
                    cb.like(cb.lower(root.get("customer").get("name")), like)));
        }
        if (status != null && !status.isBlank()) {
            OrderStatus parsed = OrderStatus.valueOf(status);
            spec = spec.and((root, cq, cb) -> cb.equal(root.get("status"), parsed));
        }

        int pageIndex = Math.max(page, 1) - 1;
        Page<Order> result = orderRepository.findAll(spec,
                PageRequest.of(pageIndex, PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt")));

        Map<String, Long> counts = new HashMap<>();
        for (OrderStatus s : OrderStatus.values()) {
            counts.put(s.name(), 0L);
        }
        for (Object[] row : orderRepository.countGroupedByStatus()) {
            counts.put(((OrderStatus) row[0]).name(), (Long) row[1]);
        }

        OrdersPage view = new OrdersPage();
        view.setOrders(result.getContent());
        view.setQuery(query);
        view.setStatus(status);
        view.setPage(Math.max(page, 1));
        view.setTotalCount(result.getTotalElements());
        view.setTotalPages(Math.max(result.getTotalPages(), 1));
        view.setCountsByStatus(counts);
        return view;
    }

    @Transactional(readOnly = true)
    public Order find(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("الطلب غير موجود."));
    }

    @Transactional
    public Order create(OrderForm form) {
        Customer customer = customerRepository.findById(Objects.requireNonNullElse(form.getCustomerId(), 0L))
                .orElseThrow(() -> new IllegalArgumentException("اختر العميل أولاً."));

        List<OrderLineForm> lines = form.getItems() == null ? List.of() : form.getItems().stream()
                .filter(l -> l.getProductId() != null && l.getProductId() > 0 && l.getQuantity() > 0)
                .toList();
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("أضف صنفاً واحداً على الأقل.");
        }

        int year = LocalDate.now().getYear();
        long nextNumber = orderRepository.countByOrderNumberStartingWith("ORD-" + year + "-") + 1;
        Order order = new Order(String.format("ORD-%d-%04d", year, nextNumber), customer,
                LocalDateTime.now(), OrderStatus.PENDING);
        order.setNotes(form.getNotes());
        order.setShippingFee(form.getShippingFee() == null ? BigDecimal.ZERO : form.getShippingFee());

        for (OrderLineForm line : lines) {
            Product product = productRepository.findById(line.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("الصنف غير موجود."));
            if (product.getStockQuantity() < line.getQuantity()) {
                throw new IllegalArgumentException("الكمية غير متاحة في المخزون: " + product.getName());
            }
            order.addItem(new OrderItem(product, line.getQuantity(), product.getUnitPrice()));
            product.setStockQuantity(product.getStockQuantity() - line.getQuantity());
        }

        return orderRepository.save(order);
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus next) {
        Order order = find(id);
        if (!order.getStatus().canMoveTo(next)) {
            throw new IllegalStateException("لا يمكن الانتقال إلى هذه الحالة من الحالة الحالية.");
        }
        order.setStatus(next);
        return order;
    }

    @Transactional
    public void adjustStock(Long productId, int delta) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("الصنف غير موجود."));
        product.setStockQuantity(Math.max(0, product.getStockQuantity() + delta));
    }
}
