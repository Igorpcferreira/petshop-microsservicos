package com.petshop.cadastro.controller;

import com.petshop.cadastro.model.Pet;
import com.petshop.cadastro.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Pets", description = "Cadastro dos pets vinculados aos tutores")
@RestController
@RequestMapping("/pets")
public class PetController {

    private final PetService service;

    public PetController(PetService service) {
        this.service = service;
    }

    @Operation(summary = "Lista todos os pets")
    @GetMapping
    public List<Pet> listar() {
        return service.listar();
    }

    @Operation(summary = "Busca um pet pelo id (usado pelo ms-servicos)")
    @GetMapping("/{id}")
    public Pet buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Cadastra um novo pet")
    @PostMapping
    public ResponseEntity<Pet> criar(@Valid @RequestBody Pet pet) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(pet));
    }

    @Operation(summary = "Atualiza um pet existente")
    @PutMapping("/{id}")
    public Pet atualizar(@PathVariable Long id, @Valid @RequestBody Pet pet) {
        return service.atualizar(id, pet);
    }

    @Operation(summary = "Remove um pet")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
