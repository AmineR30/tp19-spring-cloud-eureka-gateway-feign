package com.example.voiture.controllers;

import com.example.voiture.entities.Voiture;
import com.example.voiture.models.Client;
import com.example.voiture.repositories.VoitureRepository;
import com.example.voiture.services.ClientService;
import com.example.voiture.services.VoitureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class VoitureController {
    @Autowired
    VoitureRepository voitureRepository;

    @Autowired
    VoitureService voitureService;

    @Autowired
    ClientService clientService;

    @GetMapping(value = "/voitures", produces = {"application/json"})
    public ResponseEntity<Object> findAll() {
        return ResponseEntity.ok(voitureRepository.findAll());
    }

    @GetMapping("/voitures/{id}")
    public ResponseEntity<Object> findById(@PathVariable Long id) {
        try {
            Voiture voiture = voitureRepository.findById(id)
                    .orElseThrow(() -> new Exception("Voiture Introuvable"));
            voiture.setClient(clientService.clientById(voiture.getClientId()));
            return ResponseEntity.ok(voiture);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Voiture not found with ID: " + id);
        }
    }

    @GetMapping("/voitures/client/{id}")
    public ResponseEntity<List<Voiture>> findByClient(@PathVariable Long id) {
        Client client = clientService.clientById(id);
        if (client != null) {
            return ResponseEntity.ok(voitureRepository.findByClientId(id));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @PostMapping("/voitures/{clientId}")
    public ResponseEntity<Object> save(@PathVariable Long clientId, @RequestBody Voiture voiture) {
        Client client = clientService.clientById(clientId);
        if (client != null) {
            voiture.setClient(client);
            voiture.setClientId(clientId);
            return ResponseEntity.ok(voitureService.enregistrerVoiture(voiture));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Client not found with ID: " + clientId);
    }
}
