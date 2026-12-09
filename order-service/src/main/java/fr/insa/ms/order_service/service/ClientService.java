package fr.insa.ms.order_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import fr.insa.ms.order_service.model.Order;
import fr.insa.ms.order_service.model.Client;

@Service
public class ClientService {
	
	@Autowired
    private RestTemplate rest;
	
	public List<Client> getAllClients() {
		// TODO Auto-generated method stub
		return null;
	}

	public Client getClientById(Long id) {
		Client client = new Client(id, "Prenom", "Nom");
		return client;
		// TODO Auto-generated method stub
		//return null;
	}

	public Client addClient(Client client) {
		// TODO Auto-generated method stub
		return null;
	}

	public boolean deleteClient(Long id) {
		// TODO Auto-generated method stub
		return false;
	}

	public Client updateClient(Long id, Client client) {
		// TODO Auto-generated method stub
		return null;
	}

	public List<Order> getClientOrders(Long id) {
		// TODO Auto-generated method stub
		return null;
	}


}
