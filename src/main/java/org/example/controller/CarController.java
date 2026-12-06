package org.example.controller;

import jakarta.validation.Valid;
import org.example.domain.Car;
import org.example.domain.Client;
import org.example.dto.CarResponse;
import org.example.dto.CreateCarRequest;
import org.example.exception.ResourceNotFoundException;
import org.example.mapper.DictionaryMapper;
import org.example.repository.CarRepository;
import org.example.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarRepository carRepository;
    private final ClientRepository clientRepository;
    private final DictionaryMapper mapper;

    public CarController(CarRepository carRepository, ClientRepository clientRepository, DictionaryMapper mapper) {
        this.carRepository = carRepository;
        this.clientRepository = clientRepository;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<CarResponse> createCar(@Valid @RequestBody CreateCarRequest request) {
        if (carRepository.existsById(request.vin())) {
            throw new IllegalArgumentException("Автомобіль з таким VIN вже існує"); // Для 409 Conflict
        }
        Client owner = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new ResourceNotFoundException("Власника з таким ID не знайдено"));

        Car car = new Car(request.vin(), request.brand(), request.model(), request.year(), owner);
        carRepository.save(car);

        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(car)); // 201 Created
    }

    @GetMapping("/{vin}")
    public ResponseEntity<CarResponse> getCar(@PathVariable String vin) {
        Car car = carRepository.findById(vin)
                .orElseThrow(() -> new ResourceNotFoundException("Автомобіль не знайдено"));
        return ResponseEntity.ok(mapper.toResponse(car));
    }
}