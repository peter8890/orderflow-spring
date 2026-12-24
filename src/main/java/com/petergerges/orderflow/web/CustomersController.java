package com.petergerges.orderflow.web;

import com.petergerges.orderflow.domain.Customer;
import com.petergerges.orderflow.domain.Order;
import com.petergerges.orderflow.domain.OrderStatus;
import com.petergerges.orderflow.dto.CustomerRow;
import com.petergerges.orderflow.repo.CustomerRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Controller
public class CustomersController {

    private final CustomerRepository customerRepository;

    public CustomersController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping("/customers")
    @Transactional(readOnly = true)
    public String index(Model model) {
        List<CustomerRow> rows = customerRepository.findAll().stream()
                .map(customer -> {
                    List<Order> orders = customer.getOrders();
                    BigDecimal spent = orders.stream()
                            .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                            .map(Order::getTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    LocalDateTime last = orders.stream()
                            .map(Order::getCreatedAt)
                            .max(Comparator.naturalOrder())
                            .orElse(null);
                    return new CustomerRow(customer, orders.size(), spent, last);
                })
                .sorted(Comparator.comparing(CustomerRow::getTotalSpent).reversed())
                .toList();

        model.addAttribute("rows", rows);
        return "customers/list";
    }
}
