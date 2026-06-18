package com.petshop.cadastro.service;

import com.petshop.cadastro.exception.RecursoNaoEncontradoException;
import com.petshop.cadastro.exception.RegraNegocioException;
import com.petshop.cadastro.model.Tutor;
import com.petshop.cadastro.repository.TutorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TutorService {

    private final TutorRepository repository;

    public TutorService(TutorRepository repository) {
        this.repository = repository;
    }

    public List<Tutor> listar() {
        return repository.findAll();
    }

    public Tutor buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tutor id " + id + " nao encontrado"));
    }

    public Tutor criar(Tutor tutor) {
        // Regra de negocio: nao permitir CPF duplicado.
        if (repository.existsByCpf(tutor.getCpf())) {
            throw new RegraNegocioException("Ja existe um tutor cadastrado com o CPF " + tutor.getCpf());
        }
        tutor.setId(null);
        return repository.save(tutor);
    }

    public Tutor atualizar(Long id, Tutor dados) {
        Tutor tutor = buscarPorId(id);
        tutor.setNome(dados.getNome());
        tutor.setCpf(dados.getCpf());
        tutor.setTelefone(dados.getTelefone());
        tutor.setEmail(dados.getEmail());
        return repository.save(tutor);
    }

    public void remover(Long id) {
        Tutor tutor = buscarPorId(id);
        repository.delete(tutor);
    }
}
