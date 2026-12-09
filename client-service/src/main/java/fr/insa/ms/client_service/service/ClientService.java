package fr.insa.ms.client_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.insa.ms.client_service.model.Client;
import fr.insa.ms.client_service.repository.ClientRepository;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Client getClientById(Long id) {
        return clientRepository.findById(id).orElse(null);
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
}