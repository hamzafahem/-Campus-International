package com.campusinternational.campus_international.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campusinternational.campus_international.Dto.ClientDTO;
import com.campusinternational.campus_international.EXCEPTION.ResourceNotFoundException;
import com.campusinternational.campus_international.Entity.Client;
import com.campusinternational.campus_international.Entity.Consultant;
import com.campusinternational.campus_international.Enums.Pays;
import com.campusinternational.campus_international.Repository.ClientRepository;
import com.campusinternational.campus_international.Repository.ConsultantRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final ConsultantRepository consultantRepository;

    /**
     * Créer un nouveau client
     */
    public ClientDTO creerClient(ClientDTO clientDTO) {
        log.info("Création d'un nouveau client: {}", clientDTO.getNomComplet());

        // Vérifier si le CIN existe déjà
        if (clientRepository.existsByCin(clientDTO.getCin())) {
            throw new IllegalArgumentException("Un client avec ce CIN existe déjà");
        }

        Client client = Client.builder()
                .nomComplet(clientDTO.getNomComplet())
                .cin(clientDTO.getCin())
                .passport(clientDTO.getPassport())
                .telephone(clientDTO.getTelephone())
                .email(clientDTO.getEmail())
                .adresse(clientDTO.getAdresse())
                .ville(clientDTO.getVille())
                .paysDestination(clientDTO.getPaysDestination())
                .build();

        // Associer consultant si fourni
        if (clientDTO.getConsultantId() != null) {
            Consultant consultant = consultantRepository.findById(clientDTO.getConsultantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Consultant non trouvé"));
            client.setConsultant(consultant);
        }

        Client saved = clientRepository.save(client);
        log.info("Client créé avec succès: ID={}", saved.getId());

        return convertToDTO(saved);
    }

    /**
     * Récupérer un client par ID
     */
    public ClientDTO getClientById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé avec ID: " + id));
        return convertToDTO(client);
    }

    /**
     * Récupérer un client par CIN
     */
    public ClientDTO getClientByCin(String cin) {
        Client client = clientRepository.findByCin(cin)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé avec CIN: " + cin));
        return convertToDTO(client);
    }

    /**
     * Lister tous les clients
     */
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Rechercher des clients
     */
    public List<ClientDTO> searchClients(String keyword) {
        return clientRepository.searchClients(keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer clients par pays
     */
    public List<ClientDTO> getClientsByPays(Pays pays) {
        return clientRepository.findByPaysDestination(pays).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Mettre à jour un client
     */
    public ClientDTO updateClient(Long id, ClientDTO clientDTO) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé"));

        client.setNomComplet(clientDTO.getNomComplet());
        client.setTelephone(clientDTO.getTelephone());
        client.setEmail(clientDTO.getEmail());
        client.setAdresse(clientDTO.getAdresse());
        client.setVille(clientDTO.getVille());
        client.setPaysDestination(clientDTO.getPaysDestination());

        Client updated = clientRepository.save(client);
        return convertToDTO(updated);
    }

    /**
     * Supprimer un client
     */
    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Client non trouvé");
        }
        clientRepository.deleteById(id);
        log.info("Client supprimé: ID={}", id);
    }

    /**
     * Conversion Entity -> DTO
     */
    private ClientDTO convertToDTO(Client client) {
        return ClientDTO.builder()
                .id(client.getId())
                .nomComplet(client.getNomComplet())
                .cin(client.getCin())
                .passport(client.getPassport())
                .telephone(client.getTelephone())
                .email(client.getEmail())
                .adresse(client.getAdresse())
                .ville(client.getVille())
                .paysDestination(client.getPaysDestination())
                .consultantId(client.getConsultant() != null ? client.getConsultant().getId() : null)
                .totalPaye(client.getTotalPaye())
                .totalReste(client.getTotalReste())
                .nombreRecus(client.getRecus().size())
                .build();
    }
}
