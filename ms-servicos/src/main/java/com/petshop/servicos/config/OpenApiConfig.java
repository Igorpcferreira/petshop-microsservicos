package com.petshop.servicos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI servicosOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Pet Shop - Microsservico 2 (Servicos Agendados)")
                .description("CRUD de servicos. Consulta o ms-cadastro (8081) via REST antes de agendar. Porta 8082.")
                .version("1.0.0"));
    }
}
