package com.bfb.rental.business.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.common.exceptions.ResourceNotFoundException;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientsService {
    private final ClientsBddService clients;
    private final ClientsServiceValidator validator;
    private final ContractsBddService contracts;

    @Transactional
    public Client create(Client client) {
        Client normalized = normalized(client, null);
        validator.validate(normalized);
        return clients.save(normalized);
    }

    public Client findById(UUID id) {
        return clients.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable"));
    }

    public List<Client> findAll() { return clients.findAll(); }

    private String normalize(String value) {
        return value.strip().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
    }

    @Transactional
    public Client update(UUID id, Client client) {
        Client current = findById(id);
        Client updated = normalized(client, id);
        validator.validateUpdate(current, updated);
        return clients.save(updated);
    }

    @Transactional
    public void delete(UUID id) {
        findById(id);
        if (contracts.existsForClient(id)) {
            throw new BusinessRuleException("Ce client a des contrats : suppression impossible");
        }
        clients.delete(id);
    }

    private Client normalized(Client client, UUID id) {
        return client.toBuilder()
                .id(id)
                .lastName(normalize(client.getLastName()))
                .firstName(normalize(client.getFirstName()))
                .licenseNumber(normalize(client.getLicenseNumber()))
                .build();
    }
}
