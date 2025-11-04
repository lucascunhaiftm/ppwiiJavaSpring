package br.edu.iftm.meuAppSpringJava.service;

import java.util.List;
import java.util.Optional;

import br.edu.iftm.meuAppSpringJava.model.Order;

public interface OrderService {

    List <Order> getAllOrders();
    void saveOrder(Order order);
    Optional<Order> getOrderByID(long id);
    void deleteOrderById(long id);
}
