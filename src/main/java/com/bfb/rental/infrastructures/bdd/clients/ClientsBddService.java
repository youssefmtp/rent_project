package com.bfb.rental.infrastructures.bdd.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.infrastructures.bdd.clients.mapper.ClientEntityMapper;
import com.bfb.rental.infrastructures.bdd.clients.repositories.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientsBddService {
    private final ClientRepository repository;
    private final ClientEntityMapper mapper;

    public Client enregistrer(Client client) {
        return mapper.versModele(repository.save(mapper.versEntity(client)));
    }

    public Optional<Client> trouver(UUID id) {
        return repository.findById(id).map(mapper::versModele);
    }

    public List<Client> lister() {
        return repository.findAll().stream().map(mapper::versModele).toList();
    }

    public boolean existe(String nom, String prenom, LocalDate dateNaissance) {
        return repository.existsByNomIgnoreCaseAndPrenomIgnoreCaseAndDateNaissance(
                nom, prenom, dateNaissance);
    }

    public boolean permisExiste(String numeroPermis) {
        return repository.existsByNumeroPermis(numeroPermis);
    }
}
