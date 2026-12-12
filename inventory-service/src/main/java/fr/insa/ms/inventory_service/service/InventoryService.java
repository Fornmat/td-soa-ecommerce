package fr.insa.ms.inventory_service.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import fr.insa.ms.inventory_service.model.Order;
import fr.insa.ms.inventory_service.model.Product;
import fr.insa.ms.inventory_service.repository.ProductRepository;

@Service
@Transactional
public class InventoryService {

    private final RestTemplate rest;
    private final ProductRepository productRepository;

    private static final String ORDER_MS = "http://order-service/orders";

    public InventoryService(RestTemplate rest, ProductRepository productRepository) {
        this.rest = rest;
        this.productRepository = productRepository;
    }

    public List<Order> getAllOrders() {
        try {
            Order[] orders = rest.getForObject(ORDER_MS, Order[].class);
            return orders == null ? List.of() : Arrays.asList(orders);

        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Order Service is unavailable",
                e
            );

        } catch (HttpServerErrorException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "Error returned by Order Service",
                e
            );
        }
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product addProduct(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Product name cannot be empty"
            );
        }
        if (product.getPrice() < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Product price cannot be negative"
            );
        }
        if (product.getStock() < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Product stock cannot be negative"
            );
        }
        product.setId(null);
        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public Product getProductById(int id) {
        return productRepository.findById((long) id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found: " + id
            ));
    }

    public boolean deleteProduct(int id) {
        long productId = id;
        if (!productRepository.existsById(productId)) {
            return false;
        }
        productRepository.deleteById(productId);
        return true;
    }

    public Product updateProduct(int id, Product updatedProduct) {
        return productRepository.findById((long) id)
                .map(existing -> {
                    existing.setName(updatedProduct.getName());
                    existing.setStock(updatedProduct.getStock());
                    existing.setPrice(updatedProduct.getPrice());
                    return productRepository.save(existing);
                })
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found: " + id
                ));
    }

    @Transactional
    public Product adjustStock(Long productId, int delta) {
        if (delta == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock delta must not be zero");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found: " + productId
                ));

        int updatedStock = product.getStock() + delta;
        if (updatedStock < 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock for product " + productId + ": available " + product.getStock() + ", requested delta " + delta
            );
        }

        product.setStock(updatedStock);
        return productRepository.save(product);
    }

    public List<Order> getPendingOrders() {
        return getAllOrders().stream()
                .filter(order -> order.getStatus() != null
                        && (order.getStatus().equalsIgnoreCase("PENDING")))
                .toList();
    }
}