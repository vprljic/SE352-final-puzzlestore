package edu.prljic.puzzlestore.repositories;

import edu.prljic.puzzlestore.entities.Order;
import edu.prljic.puzzlestore.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByOrderDateTimeDesc(User user);
    Optional<Order> findByOrderNumber(String orderNumber);
}
