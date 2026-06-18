package com.petshop.cadastro.service;

import com.petshop.cadastro.exception.RecursoNaoEncontradoException;
import com.petshop.cadastro.exception.RegraNegocioException;
import com.petshop.cadastro.model.Pet;
import com.petshop.cadastro.repository.PetRepository;
import com.petshop.cadastro.repository.TutorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PetService {

    private final PetRepository repository;
    private final TutorRepository tutorRepository;

    public PetService(PetRepository repository, TutorRepository tutorRepository) {
        this.repository = repository;
        this.tutorRepository = tutorRepository;
    }

    public List<Pet> listar() {
        return repository.findAll();
    }

    public Pet buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pet id " + id + " nao encontrado"));
    }

    public Pet criar(Pet pet) {
        validarTutorExiste(pet.getTutorId());
        pet.setId(null);
        return repository.save(pet);
    }

    public Pet atualizar(Long id, Pet dados) {
        Pet pet = buscarPorId(id);
        validarTutorExiste(dados.getTutorId());
        pet.setNome(dados.getNome());
        pet.setEspecie(dados.getEspecie());
        pet.setRaca(dados.getRaca());
        pet.setIdade(dados.getIdade());
        pet.setPorte(dados.getPorte());
        pet.setTutorId(dados.getTutorId());
        return repository.save(pet);
    }

    public void remover(Long id) {
        Pet pet = buscarPorId(id);
        repository.delete(pet);
    }

    // Regra de negocio: um pet so pode existir vinculado a um tutor valido.
    private void validarTutorExiste(Long tutorId) {
        if (!tutorRepository.existsById(tutorId)) {
            throw new RegraNegocioException("Tutor id " + tutorId + " nao existe. Cadastre o tutor antes do pet.");
        }
    }
}
