package com.petshop.servicos.controller;

import com.petshop.servicos.model.ServicoAgendado;
import com.petshop.servicos.service.ServicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Servicos Agendados", description = "Agendamento de servicos (consulta o ms-cadastro antes de salvar)")
@RestController
@RequestMapping("/servicos")
public class ServicoController {

    private final ServicoService service;

    public ServicoController(ServicoService service) {
        this.service = service;
    }

    @Operation(summary = "Lista todos os servicos agendados")
    @GetMapping
    public List<ServicoAgendado> listar() {
        return service.listar();
    }

    @Operation(summary = "Busca um servico pelo id")
    @GetMapping("/{id}")
    public ServicoAgendado buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @Operation(summary = "Agenda um servico (valida o pet no ms-cadastro via REST)")
    @PostMapping
    public ResponseEntity<ServicoAgendado> criar(@Valid @RequestBody ServicoAgendado servico) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(servico));
    }

    @Operation(summary = "Atualiza um servico existente")
    @PutMapping("/{id}")
    public ServicoAgendado atualizar(@PathVariable Long id, @Valid @RequestBody ServicoAgendado servico) {
        return service.atualizar(id, servico);
    }

    @Operation(summary = "Remove um servico")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
