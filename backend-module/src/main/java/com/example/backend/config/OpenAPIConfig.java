package com.example.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuração do Swagger/OpenAPI.
 * Documenta todos os endpoints da API REST de Benefícios.
 */
@Configuration
public class OpenAPIConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("API de Gestão de Benefícios")
                .version("1.0.0")
                .description("""
                    # Sistema de Gestão de Benefícios
                    
                    API REST para gerenciamento de benefícios com funcionalidades de CRUD e transferência de valores.
                    
                    ## Funcionalidades
                    
                    - ✅ **CRUD Completo**: Criar, Listar, Atualizar e Deletar benefícios
                    - ✅ **Transferência**: Transferir valores entre benefícios com validações
                    - ✅ **Validações**: Validações de negócio e entrada de dados
                    - ✅ **Controle de Concorrência**: Pessimistic e Optimistic Locking
                    - ✅ **Exception Handling**: Tratamento centralizado de erros
                    
                    ## Tecnologias
                    
                    - Java 17
                    - Spring Boot 3.2.5
                    - Spring Data JPA
                    - Hibernate 6.4.4
                    - H2 Database
                    
                    ## Segurança
                    
                    - Validação de entrada (Bean Validation)
                    - Proteção contra SQL Injection (JPA)
                    - Proteção contra Race Conditions (Locking)
                    - Transações ACID
                    """)
                .contact(new Contact()
                    .name("Desafio Fullstack")
                    .email("contato@example.com")
                    .url("https://github.com/example/bip-teste-integrado"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080")
                    .description("Servidor de Desenvolvimento")));
    }
}
