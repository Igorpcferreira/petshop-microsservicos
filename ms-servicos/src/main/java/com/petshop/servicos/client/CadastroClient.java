package com.petshop.servicos.client;

import com.petshop.servicos.client.dto.PetDTO;
import com.petshop.servicos.client.dto.TutorDTO;
import com.petshop.servicos.exception.RegraNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

// Faz a comunicacao HTTP com o Microsservico 1 (ms-cadastro, porta 8081).
@Component
public class CadastroClient {

    private final RestClient restClient;

    public CadastroClient(RestClient.Builder builder,
                          @Value("${petshop.cadastro.url}") String urlBase) {
        this.restClient = builder.baseUrl(urlBase).build();
    }

    public PetDTO buscarPet(Long petId) {
        try {
            return restClient.get()
                    .uri("/pets/{id}", petId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (req, res) -> {
                        throw new RegraNegocioException(
                                "Pet id " + petId + " nao existe no ms-cadastro. Cadastre o pet antes de agendar.");
                    })
                    .body(PetDTO.class);
        } catch (ResourceAccessException e) {
            throw new RegraNegocioException(
                    "ms-cadastro (porta 8081) indisponivel. Inicie-o antes de criar agendamentos.");
        }
    }

    public TutorDTO buscarTutor(Long tutorId) {
        try {
            return restClient.get()
                    .uri("/tutores/{id}", tutorId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (req, res) -> {
                        throw new RegraNegocioException("Tutor id " + tutorId + " nao existe no ms-cadastro.");
                    })
                    .body(TutorDTO.class);
        } catch (ResourceAccessException e) {
            throw new RegraNegocioException("ms-cadastro (porta 8081) indisponivel.");
        }
    }
}
