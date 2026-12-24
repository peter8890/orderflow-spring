package com.petergerges.orderflow.web;

import com.petergerges.orderflow.domain.Product;
import com.petergerges.orderflow.repo.ProductRepository;
import com.petergerges.orderflow.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductsController {

    private final ProductRepository productRepository;
    private final OrderService orderService;

    public ProductsController(ProductRepository productRepository, OrderService orderService) {
        this.productRepository = productRepository;
        this.orderService = orderService;
    }

    @GetMapping
    public String index(@RequestParam(required = false) String q,
                        @RequestParam(defaultValue = "false") boolean lowOnly,
                        Model model) {
        List<Product> products;
        if (q != null && !q.isBlank()) {
            products = productRepository.search(q.trim());
        } else if (lowOnly) {
            products = productRepository.findLowStock();
        } else {
            products = productRepository.findAll();
            products.sort((a, b) -> Integer.compare(a.getStockQuantity(), b.getStockQuantity()));
        }

        BigDecimal inventoryValue = productRepository.findAll().stream()
                .map(p -> p.getUnitPrice().multiply(BigDecimal.valueOf(p.getStockQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("products", products);
        model.addAttribute("query", q);
        model.addAttribute("lowOnly", lowOnly);
        model.addAttribute("lowStockCount", productRepository.countLowStock());
        model.addAttribute("inventoryValue", inventoryValue);
        return "products/list";
    }

    @PostMapping("/{id}/stock")
    public String adjustStock(@PathVariable Long id,
                              @RequestParam int delta,
                              RedirectAttributes redirect) {
        orderService.adjustStock(id, delta);
        redirect.addFlashAttribute("flash", "تم تحديث رصيد المخزون.");
        return "redirect:/products";
    }
}
