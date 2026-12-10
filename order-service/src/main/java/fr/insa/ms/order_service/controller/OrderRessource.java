package fr.insa.ms.order_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.insa.ms.order_service.model.Order;
import fr.insa.ms.order_service.service.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderRessource {

	@Autowired
	private OrderService orderService;
	
	@GetMapping
	public List<Order> getOrders(){
		return orderService.getAllOrders();
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Order> getOrder(@PathVariable int id) {
		Order order = orderService.getOrderById(id);

        if (order == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(order);
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<Order>> getOrdersByClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(orderService.getOrdersByClientId(clientId));
    }
        
	@PostMapping
	public Order addOrder(@RequestBody Order order) {
        return orderService.addOrder(order);
    }

	@DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable int id) {
        boolean deleted = orderService.deleteOrder(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(
            @PathVariable int id,
            @RequestBody Order order) {

    	Order updated = orderService.updateOrder(id, order);

        if (updated == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/retry-stock")
    public ResponseEntity<Order> retryStock(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.retryStock(id));
    }
}
