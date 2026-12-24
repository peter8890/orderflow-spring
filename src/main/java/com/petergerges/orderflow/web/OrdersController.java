package com.petergerges.orderflow.web;

import com.petergerges.orderflow.domain.Order;
import com.petergerges.orderflow.domain.OrderStatus;
import com.petergerges.orderflow.dto.OrderForm;
import com.petergerges.orderflow.dto.OrderLineForm;
import com.petergerges.orderflow.repo.CustomerRepository;
import com.petergerges.orderflow.repo.ProductRepository;
import com.petergerges.orderflow.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrdersController {

    private final OrderService orderService;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrdersController(OrderService orderService,
                            CustomerRepository customerRepository,
                            ProductRepository productRepository) {
        this.orderService = orderService;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public String index(@RequestParam(required = false) String q,
                        @RequestParam(required = false) String status,
                        @RequestParam(defaultValue = "1") int page,
                        Model model) {
        model.addAttribute("ordersPage", orderService.search(q, status, page));
        return "orders/list";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Order order = orderService.find(id);
        model.addAttribute("order", order);
        model.addAttribute("nextStatuses", order.getStatus().allowedNext());
        return "orders/details";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        OrderForm form = new OrderForm();
        form.getItems().add(new OrderLineForm());
        form.getItems().add(new OrderLineForm());
        model.addAttribute("form", form);
        addFormData(model);
        return "orders/form";
    }

    @PostMapping
    public String create(@ModelAttribute("form") OrderForm form,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            Order order = orderService.create(form);
            redirect.addFlashAttribute("flash", "تم إنشاء الطلب " + order.getOrderNumber() + " بنجاح.");
            return "redirect:/orders/" + order.getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            addFormData(model);
            return "orders/form";
        }
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam OrderStatus status,
                               RedirectAttributes redirect) {
        try {
            Order order = orderService.updateStatus(id, status);
            redirect.addFlashAttribute("flash", "تم تحديث حالة الطلب إلى «" + order.getStatus().getArabicLabel() + "».");
        } catch (IllegalStateException ex) {
            redirect.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    private void addFormData(Model model) {
        model.addAttribute("customers", customerRepository.findAllByOrderByNameAsc());
        model.addAttribute("products", productRepository.findByActiveTrueOrderByNameAsc());
    }
}
