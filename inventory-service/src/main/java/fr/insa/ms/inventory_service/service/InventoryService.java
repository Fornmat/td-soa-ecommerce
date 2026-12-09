package fr.insa.ms.inventory_service.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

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
        Order[] orders = rest.getForObject(ORDER_MS, Order[].class);
        return orders == null ? List.of() : Arrays.asList(orders);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product addProduct(Product product) {
        product.setId(null);
        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public Product getProductById(int id) {
        return productRepository.findById((long) id).orElse(null);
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
                    return productRepository.save(existing);
                })
                .orElse(null);
    }

    public List<Order> getPendingOrders() {
        return getAllOrders().stream()
                .filter(order -> order.getStatus() != null
                        && (order.getStatus().equalsIgnoreCase("PENDING")
                        || order.getStatus().equalsIgnoreCase("CREATED")))
                .toList();
    }
}