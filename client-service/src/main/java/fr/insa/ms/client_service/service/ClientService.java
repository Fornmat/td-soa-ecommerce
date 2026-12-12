package fr.insa.ms.client_service.service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import fr.insa.ms.client_service.model.Client;
import fr.insa.ms.client_service.model.Order;
import fr.insa.ms.client_service.repository.ClientRepository;

@Service
@Transactional
public class ClientService {

    private static final String ORDER_MS = "http://order-service/orders";

    private final RestTemplate rest;
    private final ClientRepository clientRepository;

    public ClientService(RestTemplate rest, ClientRepository clientRepository) {
        this.rest = rest;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Client getClientById(Long id) {
        return clientRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Client not found: " + id
            ));
    }

    public Client addClient(Client client) {
        client.setId(null); // Garantit la création d'un nouvel enregistrement en base
        return clientRepository.save(client);
    }

    public boolean deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            return false;
        }
        clientRepository.deleteById(id);
        return true;
    }

    public Client updateClient(Long id, Client updatedClient) {
        return clientRepository.findById(id)
                .map(existing -> {
                    existing.setLastName(updatedClient.getLastName());
                    existing.setFirstName(updatedClient.getFirstName());
                    existing.setEmail(updatedClient.getEmail());
                    existing.setPhone(updatedClient.getPhone());
                    existing.setAddress(updatedClient.getAddress());
                    return clientRepository.save(existing);
                })
                .orElse(null);
    }

    public List<Order> getClientOrders(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found: " + clientId);
        }

        try {
            Order[] orders = rest.getForObject(
                    ORDER_MS + "/client/" + clientId,
                    Order[].class
            );
            return orders != null ? Arrays.asList(orders) : Collections.emptyList();
        } catch (HttpClientErrorException.NotFound ex) {
            return Collections.emptyList();
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to fetch orders from order-service",
                    ex
            );
        }
    }

   
}