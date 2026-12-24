package com.petergerges.orderflow.repo;

import com.petergerges.orderflow.domain.Order;
import com.petergerges.orderflow.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    List<Order> findTop5ByOrderByCreatedAtDesc();

    long countByOrderNumberStartingWith(String prefix);

    @Query("select o.status, count(o) from Order o group by o.status")
    List<Object[]> countGroupedByStatus();

    long countByStatusIn(Collection<OrderStatus> statuses);
}
