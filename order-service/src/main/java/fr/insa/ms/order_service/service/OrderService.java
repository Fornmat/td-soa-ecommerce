package fr.insa.ms.order_service.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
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

    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_PENDING = "PENDING";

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
        } catch (ResourceAccessException ex) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Order Service is unavailable",
                ex
            );

        } catch (HttpServerErrorException ex) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Error returned by Order Service",
                ex
            );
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
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Client Service is unavailable",
                ex
            );
        }
    }

    private Map<Long, Product> fetchAndValidateProducts(List<OrderItem> items) {
        Map<Long, Product> productsById = new HashMap<>();
        if (items == null || items.isEmpty()) {
            return productsById;
        }

        for (OrderItem item : items) {
            if (item.getProductId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productId is required for each order item");
            }
            if (item.getQuantity() <= 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be greater than 0");
            }

            Long productId = item.getProductId();
            if (!productsById.containsKey(productId)) {
                Product product = getProductById(productId.intValue());
                if (product == null) {
                    throw new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found: " + productId
                    );
                }
                productsById.put(productId, product);
            }
        }

        return productsById;
    }

    private Map<Long, Integer> aggregateQuantitiesByProduct(List<OrderItem> items) {
        Map<Long, Integer> requestedByProduct = new LinkedHashMap<>();
        if (items == null) {
            return requestedByProduct;
        }
        for (OrderItem item : items) {
            requestedByProduct.merge(item.getProductId(), item.getQuantity(), Integer::sum);
        }
        return requestedByProduct;
    }

    private boolean hasSufficientStock(Map<Long, Integer> requestedByProduct, Map<Long, Product> productsById) {
        for (Map.Entry<Long, Integer> entry : requestedByProduct.entrySet()) {
            Product product = productsById.get(entry.getKey());
            if (product.getStock() < entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order getOrderById(int id) {
        return orderRepository.findById((long) id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Order not found: " + id
            ));
    }

    @Transactional(readOnly = true)
    public List<Order> getOrdersByClientId(Long clientId) {
        verifyClientExists(clientId);
        return orderRepository.findByClientId(clientId);
    }

    public Order addOrder(Order order) {
        verifyClientExists(order.getClientId());

        Map<Long, Product> productsById = fetchAndValidateProducts(order.getItems());
        Map<Long, Integer> requestedByProduct = aggregateQuantitiesByProduct(order.getItems());
        boolean stockAvailable = hasSufficientStock(requestedByProduct, productsById);

        String calculatedStatus = stockAvailable ? STATUS_CONFIRMED : STATUS_PENDING;

        double total = 0.0;
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                Product product = productsById.get(item.getProductId());
                double unitPrice = product != null ? product.getPrice() : 0.0;

                item.setId(null);
                item.setOrder(order);
                item.setUnitPrice(unitPrice);

                total += unitPrice * item.getQuantity();
            }
        }

        order.setId(null);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(calculatedStatus);
        order.setTotalAmount(total);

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

    public Order retryStock(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found: " + orderId
                ));

        String currentStatus = order.getStatus();
        boolean eligible = STATUS_PENDING.equalsIgnoreCase(currentStatus);

        if (!eligible) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order " + orderId + " cannot retry stock reservation from status: " + currentStatus
            );
        }

        Map<Long, Product> productsById = fetchAndValidateProducts(order.getItems());
        Map<Long, Integer> requestedByProduct = aggregateQuantitiesByProduct(order.getItems());
        boolean stockAvailable = hasSufficientStock(requestedByProduct, productsById);

        String nextStatus = stockAvailable ? STATUS_CONFIRMED : STATUS_PENDING;

        order.setStatus(nextStatus);
        return orderRepository.save(order);
    }

}