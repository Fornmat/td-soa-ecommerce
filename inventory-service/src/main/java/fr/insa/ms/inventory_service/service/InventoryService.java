package fr.insa.ms.inventory_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import fr.insa.ms.inventory_service.model.Order;
import fr.insa.ms.inventory_service.model.Product;

@Service
public class InventoryService {

	@Autowired
    private RestTemplate rest;

    private static final String ORDER_MS = "http://OrderService/orders";
    
    public List<Order> getAllOrders() {
        Order[] orders = rest.getForObject(ORDER_MS , Order[].class);
        return orders == null
                ? List.of()
                : List.of(orders);
    }
    
	public List<Product> getAllProducts() {
		// TODO Auto-generated method stub
		return null;
	}

	public Product addProduct(Product product) {
		// TODO Auto-generated method stub
		return null;
	}

	public Product getProductById(int id) {
		// TODO Auto-generated method stub
		return null;
	}

	public boolean deleteProduct(int id) {
		// TODO Auto-generated method stub
		return false;
	}

	public Product updateProduct(int id, Product product) {
		// TODO Auto-generated method stub
		return null;
	}

	public List<Order> getPendingOrders() {
		// TODO Auto-generated method stub
		return null;
	}

}
