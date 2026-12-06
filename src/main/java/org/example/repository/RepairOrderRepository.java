package org.example.repository;

import org.example.domain.OrderStatus;
import org.example.domain.RepairOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairOrderRepository extends JpaRepository<RepairOrder, String> {
    List<RepairOrder> findByStatus(OrderStatus status);
}