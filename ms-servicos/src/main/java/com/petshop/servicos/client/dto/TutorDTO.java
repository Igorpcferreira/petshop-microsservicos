package com.petshop.servicos.client.dto;

// Espelha apenas os campos que precisamos da resposta do ms-cadastro (GET /tutores/{id}).
public record TutorDTO(Long id, String nome) {
}
