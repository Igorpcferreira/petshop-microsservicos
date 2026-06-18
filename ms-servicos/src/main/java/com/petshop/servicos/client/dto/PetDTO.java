package com.petshop.servicos.client.dto;

// Espelha apenas os campos que precisamos da resposta do ms-cadastro (GET /pets/{id}).
public record PetDTO(Long id, String nome, String especie, Long tutorId) {
}
