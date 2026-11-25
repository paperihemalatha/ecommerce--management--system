package com.ecommerce.ecommerce_management_system.controller;

import com.ecommerce.ecommerce_management_system.entity.Order;
import com.ecommerce.ecommerce_management_system.entity.Product;
import com.ecommerce.ecommerce_management_system.repository.OrderRepository;
import com.ecommerce.ecommerce_management_system.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderController(
            OrderRepository orderRepository,
            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @PostMapping
    @Transactional
    public Order addOrder(@RequestBody Order order) {
        if (order.getProductId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product ID is required."
            );
        }

        if (order.getQuantity() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero."
            );
        }

        Product product = productRepository.findById(order.getProductId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found."
                ));

        if (product.getStockQuantity() < order.getQuantity()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Not enough stock for " + product.getName() + "."
            );
        }

        product.setStockQuantity(
                product.getStockQuantity() - order.getQuantity()
        );

        order.setProductName(product.getName());

        productRepository.save(product);
        return orderRepository.save(order);
    }

    @PutMapping("/{id}")
    public Order updateOrder(
            @PathVariable Long id,
            @RequestBody Order order) {

        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found."
                ));

        existingOrder.setCustomerName(order.getCustomerName());
        existingOrder.setProductId(order.getProductId());
        existingOrder.setProductName(order.getProductName());
        existingOrder.setQuantity(order.getQuantity());
        existingOrder.setTotalPrice(order.getTotalPrice());
        existingOrder.setStatus(order.getStatus());
        existingOrder.setOrderDate(order.getOrderDate());

        return orderRepository.save(existingOrder);
    }

    @PutMapping("/{id}/cancel")
    @Transactional
    public Order cancelOrder(
            @PathVariable Long id,
            @RequestParam String customerName) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found."
                ));

        if (order.getCustomerName() == null
                || !order.getCustomerName().equalsIgnoreCase(customerName.trim())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This order does not belong to this customer."
            );
        }

        String status = order.getStatus();

        if (status == null
                || !(status.equalsIgnoreCase("Pending")
                || status.equalsIgnoreCase("Processing"))) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only Pending or Processing orders can be cancelled."
            );
        }

        if (order.getProductId() != null) {
            Product product = productRepository.findById(order.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product for this order was not found."
                    ));

            product.setStockQuantity(
                    product.getStockQuantity() + order.getQuantity()
            );
            productRepository.save(product);
        }

        order.setStatus("Cancelled");
        return orderRepository.save(order);
    }

    @DeleteMapping("/{id}")
    public void deleteOrder(@PathVariable Long id) {
        orderRepository.deleteById(id);
    }

    @GetMapping("/customer/{customerName}")
    public List<Order> getOrdersByCustomerName(
            @PathVariable String customerName) {
        return orderRepository.findByCustomerName(customerName);
    }
}