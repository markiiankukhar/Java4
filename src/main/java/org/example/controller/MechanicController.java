package org.example.controller;

import jakarta.validation.Valid;
import org.example.domain.Mechanic;
import org.example.dto.CreateMechanicRequest;
import org.example.dto.MechanicResponse;
import org.example.exception.ResourceNotFoundException;
import org.example.mapper.DictionaryMapper;
import org.example.repository.MechanicRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mechanics")
public class MechanicController {

    private final MechanicRepository repository;
    private final DictionaryMapper mapper;

    public MechanicController(MechanicRepository repository, DictionaryMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<MechanicResponse> createMechanic(@Valid @RequestBody CreateMechanicRequest request) {
        if (repository.existsById(request.id())) {
            throw new IllegalArgumentException("Механік з таким ID вже існує");
        }
        Mechanic mechanic = repository.save(mapper.toEntity(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(mechanic));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MechanicResponse> getMechanic(@PathVariable String id) {
        Mechanic mechanic = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Механіка не знайдено"));
        return ResponseEntity.ok(mapper.toResponse(mechanic));
    }
}