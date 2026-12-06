package org.example.dto;

public record CarResponse(String vin, String brand, String model, int year, ClientResponse owner) {}