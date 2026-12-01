package com.trokr.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI trokrOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Trokr API")
                        .version("1.0.0")
                        .description("""
                                Plataforma de trocas sem dinheiro entre usuários.
                                Os erros seguem a RFC 9457 (application/problem+json).
                                """))
                .servers(List.of(new Server()
                        .url("http://localhost:8090")
                        .description("Ambiente local")));
    }
}