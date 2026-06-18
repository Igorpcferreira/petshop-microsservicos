package com.petshop.cadastro.controller;

import com.petshop.cadastro.model.Tutor;
import com.petshop.cadastro.service.TutorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Tutores", description = "Cadastro dos donos dos pets")
@RestController
@RequestMapping("/tutores")
public class TutorController {

    private final TutorService service;

    public TutorController(TutorService service) {
        this.service = service;
    }

    @Operation(summary = "Lista todos os tutores")
    @GetMapping
    public List<Tutor> listar() {
        return service.listar();
    }

    @Operation(summary = "Busca um tutor pelo id")
    @GetMapping("/{id}")
    public Tutor buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Cadastra um novo tutor")
    @PostMapping
    public ResponseEntity<Tutor> criar(@Valid @RequestBody Tutor tutor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(tutor));
    }

    @Operation(summary = "Atualiza um tutor existente")
    @PutMapping("/{id}")
    public Tutor atualizar(@PathVariable Long id, @Valid @RequestBody Tutor tutor) {
        return service.atualizar(id, tutor);
    }

    @Operation(summary = "Remove um tutor")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
