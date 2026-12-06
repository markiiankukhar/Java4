package org.example.mapper;

import org.example.domain.Car;
import org.example.domain.Client;
import org.example.domain.Mechanic;
import org.example.dto.*;
import org.springframework.stereotype.Component;

@Component
public class DictionaryMapper {

    public ClientResponse toResponse(Client client) {
        return new ClientResponse(client.getId(), client.getName(), client.getPhone());
    }

    public Client toEntity(CreateClientRequest request) {
        return new Client(request.id(), request.name(), request.phone());
    }

    public MechanicResponse toResponse(Mechanic mechanic) {
        return new MechanicResponse(mechanic.getId(), mechanic.getName(), mechanic.getSpecialization(), mechanic.isBusy());
    }

    public Mechanic toEntity(CreateMechanicRequest request) {
        return new Mechanic(request.id(), request.name(), request.specialization());
    }

    public CarResponse toResponse(Car car) {
        return new CarResponse(car.getVin(), car.getBrand(), car.getModel(), car.getYear(), toResponse(car.getOwner()));
    }
}