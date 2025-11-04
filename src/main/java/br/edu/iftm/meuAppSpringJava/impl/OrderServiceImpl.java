package br.edu.iftm.meuAppSpringJava.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.edu.iftm.meuAppSpringJava.model.Order;
import br.edu.iftm.meuAppSpringJava.model.OrderItem;
import br.edu.iftm.meuAppSpringJava.model.Product;
import br.edu.iftm.meuAppSpringJava.repository.OrderItemRepository;
import br.edu.iftm.meuAppSpringJava.repository.OrderRepository;
import br.edu.iftm.meuAppSpringJava.repository.ProductRepository;
import br.edu.iftm.meuAppSpringJava.service.OrderService;

@Service
public class OrderServiceImpl implements OrderService{

    private final ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;

    OrderServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public Optional<Order> getOrderByID(long id) {
        return orderRepository.findById(id);
    }

    @Override
    public void saveOrder(Order order) throws IllegalStateException{
   
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                Optional<Product> productOpt = Optional.of(item.getProduct());
                    if (productOpt.isPresent()) {
                        productOpt = productRepository.findById(productOpt.get().getId());
                        Product product = productOpt.get();
                        Integer amount = item.getQuantity();
                        if (item.getId() != null){
                            Optional<OrderItem> optOrderItem = orderItemRepository.findById(item.getId());
                            if (optOrderItem.isPresent()) {
                                OrderItem orderItem = optOrderItem.get();
                                amount -= orderItem.getQuantity();
                            } 
                        }
                        if (product.getStock() - amount < 0) {
                            throw new IllegalStateException("Estoque insuficiente para o produto: " + product.getName());
                        }
                        product.setStock(product.getStock() - amount);
                        productRepository.save(product);
                    }
                item.setOrder(order);
            }
        }
        order.calculateTotal();
        orderRepository.save(order);
    }

    @Override
    public void deleteOrderById(long id) {
        orderRepository.deleteById(id);
    }
}
