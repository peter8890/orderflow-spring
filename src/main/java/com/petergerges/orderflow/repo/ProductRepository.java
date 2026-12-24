package com.petergerges.orderflow.repo;

import com.petergerges.orderflow.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrueOrderByNameAsc();

    @Query("select p from Product p where p.stockQuantity <= p.reorderLevel order by p.stockQuantity asc")
    List<Product> findLowStock();

    @Query("select count(p) from Product p where p.stockQuantity <= p.reorderLevel")
    long countLowStock();

    @Query("select p from Product p where lower(p.name) like lower(concat('%', :term, '%')) " +
           "or lower(p.sku) like lower(concat('%', :term, '%')) " +
           "or lower(p.category) like lower(concat('%', :term, '%')) order by p.stockQuantity asc")
    List<Product> search(String term);
}
