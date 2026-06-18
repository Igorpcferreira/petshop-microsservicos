package com.petshop.servicos.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class ServicoAgendado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "O tipo de servico e obrigatorio")
    @Enumerated(EnumType.STRING)
    private TipoServico tipo;

    private String descricao;

    @NotNull(message = "A data/hora do agendamento e obrigatoria")
    @Future(message = "O agendamento deve ser para uma data futura")
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    private StatusServico status;

    @NotNull(message = "O valor e obrigatorio")
    @Positive(message = "O valor deve ser maior que zero")
    private BigDecimal valor;

    @NotNull(message = "O servico deve estar vinculado a um pet (petId)")
    private Long petId;

    // Dados "fotografados" do ms-cadastro no momento do agendamento (facilita a leitura).
    private String petNome;
    private String tutorNome;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TipoServico getTipo() { return tipo; }
    public void setTipo(TipoServico tipo) { this.tipo = tipo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }

    public StatusServico getStatus() { return status; }
    public void setStatus(StatusServico status) { this.status = status; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }

    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }

    public String getPetNome() { return petNome; }
    public void setPetNome(String petNome) { this.petNome = petNome; }

    public String getTutorNome() { return tutorNome; }
    public void setTutorNome(String tutorNome) { this.tutorNome = tutorNome; }
}
