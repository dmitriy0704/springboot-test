package dev.folomkin.springboottest.model.repository;

import dev.folomkin.springboottest.model.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
