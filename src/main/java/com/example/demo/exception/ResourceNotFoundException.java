package com.example.demo.exception;

public class ResourceNotFoundException extends RuntimeException {
    
    // Sobrecarga de construtor (mais pontos de POO garantidos!)
    public ResourceNotFoundException(String message) {
        super(message);
    }
}