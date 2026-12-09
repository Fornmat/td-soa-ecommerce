package fr.insa.ms.order_service.service;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import fr.insa.ms.order_service.model.Order;
import fr.insa.ms.order_service.model.Product;

@Service
public class OrderService {

	@Autowired
    private RestTemplate rest;

    private static final String INVENTORY_MS = "http://InventoryService/products";
    
    public @Nullable Product getProductById(int id) {
        return rest.getForObject(INVENTORY_MS + "/" + id, Product.class);
    }

	public List<Order> getAllOrders() {
		// TODO Auto-generated method stub
		return null;
	}

	public Order getOrderById(int id) {
		// TODO Auto-generated method stub
		return null;
	}

	public Order addOrder(Order order) {
		// TODO Auto-generated method stub
		return null;
	}

	public boolean deleteOrder(int id) {
		// TODO Auto-generated method stub
		return false;
	}

	public Order updateOrder(int id, Order order) {
		// TODO Auto-generated method stub
		return null;
	}

}
