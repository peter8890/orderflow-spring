package com.petergerges.orderflow.config;

import com.petergerges.orderflow.domain.*;
import com.petergerges.orderflow.repo.CustomerRepository;
import com.petergerges.orderflow.repo.OrderRepository;
import com.petergerges.orderflow.repo.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Loads a demo catalogue, customers and 45 days of order history so the
 * dashboard has meaningful data on a fresh start.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public DataSeeder(ProductRepository productRepository,
                      CustomerRepository customerRepository,
                      OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        List<Product> products = productRepository.saveAll(List.of(
                new Product("LP-1001", "لابتوب Lenovo ThinkPad E14", "إلكترونيات", new BigDecimal("28500"), 14, 5),
                new Product("MN-2410", "شاشة Dell 24 بوصة", "إلكترونيات", new BigDecimal("6200"), 8, 4),
                new Product("KB-3301", "كيبورد ميكانيكي Redragon", "ملحقات", new BigDecimal("1850"), 42, 10),
                new Product("MS-2201", "ماوس لاسلكي Logitech M330", "ملحقات", new BigDecimal("950"), 63, 15),
                new Product("PR-1102", "طابعة HP LaserJet M111", "طابعات", new BigDecimal("5400"), 6, 3),
                new Product("RT-4401", "راوتر TP-Link Archer AX23", "شبكات", new BigDecimal("2300"), 21, 6),
                new Product("ST-5501", "هارد SSD 1TB NVMe", "تخزين", new BigDecimal("3100"), 35, 10),
                new Product("CB-1201", "كابل HDMI 2 متر", "كابلات", new BigDecimal("180"), 120, 30),
                new Product("IN-1060", "حبر طابعة HP 106A", "مستهلكات", new BigDecimal("780"), 4, 8),
                new Product("CH-7701", "كرسي مكتبي مريح", "أثاث", new BigDecimal("4300"), 3, 5),
                new Product("DS-8801", "مكتب خشبي 120 سم", "أثاث", new BigDecimal("5600"), 5, 4),
                new Product("HS-9901", "سماعة Jabra Evolve 40", "ملحقات", new BigDecimal("4200"), 9, 3)
        ));

        List<Customer> customers = customerRepository.saveAll(List.of(
                new Customer("شركة النيل للتجارة", "0100 123 4567", "القاهرة", "purchasing@nile-trade.com"),
                new Customer("مؤسسة الأفق للمقاولات", "0111 987 6543", "الجيزة", "office@alofoq.com"),
                new Customer("مكتب الرياض للاستشارات", "0122 555 1212", "الإسكندرية", "info@riyadh-consult.com"),
                new Customer("شركة دلتا للصناعات الغذائية", "0106 444 7788", "طنطا", "it@delta-foods.com"),
                new Customer("مركز المدينة الطبي", "0128 333 9090", "القاهرة", "admin@city-medical.com"),
                new Customer("شركة سماء للخدمات اللوجستية", "0109 777 3434", "الإسماعيلية", "ops@sama-logistics.com"),
                new Customer("شركة بريق للدعاية والإعلان", "0155 222 6060", "القاهرة", "hello@bareeq-ads.com"),
                new Customer("مصنع الوفاء للبلاستيك", "0127 888 1919", "العاشر من رمضان", "sales@elwafa-plast.com")
        ));

        Random random = new Random(2026);
        LocalDate start = LocalDate.now().minusDays(44);
        List<Order> orders = new ArrayList<>();
        int orderNo = 1;

        for (int day = 0; day < 45; day++) {
            LocalDate date = start.plusDays(day);
            int perDay = random.nextInt(3);
            for (int k = 0; k < perDay; k++) {
                long age = LocalDate.now().toEpochDay() - date.toEpochDay();
                OrderStatus status;
                int roll = random.nextInt(100);
                if (age > 12) {
                    status = roll < 6 ? OrderStatus.CANCELLED : OrderStatus.DELIVERED;
                } else if (age > 4) {
                    status = roll < 20 ? OrderStatus.SHIPPED : OrderStatus.DELIVERED;
                } else if (age > 1) {
                    status = roll < 45 ? OrderStatus.CONFIRMED : OrderStatus.SHIPPED;
                } else {
                    status = roll < 65 ? OrderStatus.PENDING : OrderStatus.CONFIRMED;
                }

                Customer customer = customers.get(random.nextInt(customers.size()));
                Order order = new Order(String.format("ORD-%d-%04d", date.getYear(), orderNo),
                        customer,
                        date.atTime(9 + random.nextInt(10), random.nextInt(60)),
                        status);
                order.setShippingFee(random.nextInt(4) == 0 ? BigDecimal.ZERO : new BigDecimal("75"));
                if (random.nextInt(5) == 0) {
                    order.setNotes("التسليم داخل مواعيد العمل الرسمية فقط.");
                }

                List<Product> shuffled = new ArrayList<>(products);
                java.util.Collections.shuffle(shuffled, random);
                int picks = 1 + random.nextInt(4);
                for (int p = 0; p < picks; p++) {
                    Product product = shuffled.get(p);
                    int qty = product.getUnitPrice().compareTo(new BigDecimal("500")) < 0
                            ? 2 + random.nextInt(6)
                            : 1 + random.nextInt(3);
                    order.addItem(new OrderItem(product, qty, product.getUnitPrice()));
                }

                orders.add(order);
                orderNo++;
            }
        }

        orderRepository.saveAll(orders);
    }
}
