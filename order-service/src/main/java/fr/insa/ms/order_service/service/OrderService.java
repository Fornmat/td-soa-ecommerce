package fr.insa.ms.order_service.service;

import java.time.LocalDateTime;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import fr.insa.ms.order_service.model.Client;
import fr.insa.ms.order_service.model.Order;
import fr.insa.ms.order_service.model.OrderItem;
import fr.insa.ms.order_service.model.Product;
import fr.insa.ms.order_service.repository.OrderRepository;

@Service
@Transactional
public class OrderService {

    private final RestTemplate rest;
    private final OrderRepository orderRepository;

    private static final String INVENTORY_MS = "http://inventory-service/products";
    private static final String CLIENT_MS = "http://client-service/clients";

    public OrderService(RestTemplate rest, OrderRepository orderRepository) {
        this.rest = rest;
        this.orderRepository = orderRepository;
    }

    public @Nullable Product getProductById(int id) {
        try {
            return rest.getForObject(INVENTORY_MS + "/" + id, Product.class);
        } catch (HttpClientErrorException.NotFound ex) {
            return null;
        }
    }

    public void verifyClientExists(Long clientId) {
        if (clientId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "clientId is required");
        }
        try {
            Client client = rest.getForObject(CLIENT_MS + "/" + clientId, Client.class);
            if (client == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found: " + clientId);
            }
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found: " + clientId);
        }
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(int id) {
        return orderRepository.findById((long) id).orElse(null);
    }

    public Order addOrder(Order order) {
        verifyClientExists(order.getClientId());

        order.setId(null);
        if (order.getOrderDate() == null) {
            order.setOrderDate(LocalDateTime.now());
        }
        if (order.getStatus() == null || order.getStatus().isBlank()) {
            order.setStatus("CREATED");
        }
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                item.setId(null);
                item.setOrder(order);
            }
        }
        return orderRepository.save(order);
    }

    public boolean deleteOrder(int id) {
        long orderId = id;
        if (!orderRepository.existsById(orderId)) {
            return false;
        }
        orderRepository.deleteById(orderId);
        return true;
    }

    public Order updateOrder(int id, Order updatedOrder) {
        return orderRepository.findById((long) id)
                .map(existing -> {
                    if (updatedOrder.getClientId() != null) {
                        verifyClientExists(updatedOrder.getClientId());
                        existing.setClientId(updatedOrder.getClientId());
                    }
                    if (updatedOrder.getStatus() != null) {
                        existing.setStatus(updatedOrder.getStatus());
                    }
                    if (updatedOrder.getItems() != null) {
                        existing.getItems().clear();
                        for (OrderItem item : updatedOrder.getItems()) {
                            item.setId(null);
                            item.setOrder(existing);
                            existing.getItems().add(item);
                        }
                    }
                    return orderRepository.save(existing);
                })
                .orElse(null);
    }
}