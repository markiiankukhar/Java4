package org.example.controller;

import jakarta.validation.Valid;
import org.example.domain.Client;
import org.example.dto.ClientResponse;
import org.example.dto.CreateClientRequest;
import org.example.exception.ResourceNotFoundException;
import org.example.mapper.DictionaryMapper;
import org.example.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientRepository repository;
    private final DictionaryMapper mapper;

    public ClientController(ClientRepository repository, DictionaryMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<ClientResponse> createClient(@Valid @RequestBody CreateClientRequest request) {
        if (repository.existsById(request.id())) {
            throw new IllegalArgumentException("Клієнт з таким ID вже існує"); // Буде оброблено як 409 Conflict
        }
        Client client = repository.save(mapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(client)); // 201 Created
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientResponse> getClient(@PathVariable String id) {
        Client client = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Клієнта не знайдено"));
        return ResponseEntity.ok(mapper.toResponse(client));
    }
}