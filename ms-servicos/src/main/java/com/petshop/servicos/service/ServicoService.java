package com.petshop.servicos.service;

import com.petshop.servicos.client.CadastroClient;
import com.petshop.servicos.client.dto.PetDTO;
import com.petshop.servicos.client.dto.TutorDTO;
import com.petshop.servicos.exception.RecursoNaoEncontradoException;
import com.petshop.servicos.model.ServicoAgendado;
import com.petshop.servicos.model.StatusServico;
import com.petshop.servicos.repository.ServicoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServicoService {

    private final ServicoRepository repository;
    private final CadastroClient cadastroClient;

    public ServicoService(ServicoRepository repository, CadastroClient cadastroClient) {
        this.repository = repository;
        this.cadastroClient = cadastroClient;
    }

    public List<ServicoAgendado> listar() {
        return repository.findAll();
    }

    public ServicoAgendado buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Servico id " + id + " nao encontrado"));
    }

    public ServicoAgendado criar(ServicoAgendado servico) {
        // Comunicacao REST: valida no ms-cadastro se o pet existe e enriquece com os nomes.
        vincularDadosDoCadastro(servico);
        servico.setId(null);
        if (servico.getStatus() == null) {
            servico.setStatus(StatusServico.AGENDADO);
        }
        return repository.save(servico);
    }

    public ServicoAgendado atualizar(Long id, ServicoAgendado dados) {
        ServicoAgendado servico = buscarPorId(id);
        vincularDadosDoCadastro(dados);
        servico.setTipo(dados.getTipo());
        servico.setDescricao(dados.getDescricao());
        servico.setDataHora(dados.getDataHora());
        servico.setStatus(dados.getStatus() != null ? dados.getStatus() : servico.getStatus());
        servico.setValor(dados.getValor());
        servico.setPetId(dados.getPetId());
        servico.setPetNome(dados.getPetNome());
        servico.setTutorNome(dados.getTutorNome());
        return repository.save(servico);
    }

    public void remover(Long id) {
        ServicoAgendado servico = buscarPorId(id);
        repository.delete(servico);
    }

    private void vincularDadosDoCadastro(ServicoAgendado servico) {
        PetDTO pet = cadastroClient.buscarPet(servico.getPetId());
        TutorDTO tutor = cadastroClient.buscarTutor(pet.tutorId());
        servico.setPetNome(pet.nome());
        servico.setTutorNome(tutor.nome());
    }
}
