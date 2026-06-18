package com.petshop.servicos.repository;

import com.petshop.servicos.model.ServicoAgendado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicoRepository extends JpaRepository<ServicoAgendado, Long> {
    List<ServicoAgendado> findByPetId(Long petId);
}
