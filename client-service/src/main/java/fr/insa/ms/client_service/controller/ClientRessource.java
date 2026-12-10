package fr.insa.ms.client_service.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.jaxb.SpringDataJaxb.OrderDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.insa.ms.client_service.model.Client;
import fr.insa.ms.client_service.model.Order;
import fr.insa.ms.client_service.service.ClientService;

@RestController
@RequestMapping("/clients")
public class ClientRessource {
	
	@Autowired
	private ClientService clientService;
	
	@GetMapping
	public List<Client> getClients(){
		return clientService.getAllClients();
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<Client> getClient(@PathVariable Long id) {
		Client client = clientService.getClientById(id);

        if (client == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(client);
    }
	
	@PostMapping
	public Client addClient(@RequestBody Client client) {
        return clientService.addClient(client);
    }

	@DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@PathVariable Long id) {
        boolean deleted = clientService.deleteClient(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(
            @PathVariable Long id,
            @RequestBody Client client) {

    	Client updated = clientService.updateClient(id, client);

        if (updated == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}/orders")
    public ResponseEntity<List<Order>> getOrdersForClient(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getClientOrders(id));
    }
    
}