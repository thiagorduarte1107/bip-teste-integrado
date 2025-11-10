package com.example.backend;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * Testes de integração para o BeneficioController.
 * Testa os endpoints REST e a integração com o banco de dados.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BeneficioControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveListarTodosBeneficios() throws Exception {
        mockMvc.perform(get("/api/v1/beneficios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$[0].nome").exists())
                .andExpect(jsonPath("$[0].valor").exists());
    }

    @Test
    void deveListarApenasAtivos() throws Exception {
        mockMvc.perform(get("/api/v1/beneficios/ativos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].ativo", everyItem(is(true))));
    }

    @Test
    void deveBuscarBeneficioPorId() throws Exception {
        mockMvc.perform(get("/api/v1/beneficios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Beneficio A"))
                .andExpect(jsonPath("$.valor").value(1000.00));
    }

    @Test
    void deveRetornar404QuandoBeneficioNaoExiste() throws Exception {
        mockMvc.perform(get("/api/v1/beneficios/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarNovoBeneficio() throws Exception {
        BeneficioDTO dto = new BeneficioDTO();
        dto.setNome("Beneficio Teste");
        dto.setDescricao("Descrição Teste");
        dto.setValor(new BigDecimal("500.00"));
        dto.setAtivo(true);

        mockMvc.perform(post("/api/v1/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Beneficio Teste"))
                .andExpect(jsonPath("$.valor").value(500.00));
    }

    @Test
    void deveValidarCamposObrigatoriosAoCriar() throws Exception {
        BeneficioDTO dto = new BeneficioDTO();
        // Nome vazio - deve falhar

        mockMvc.perform(post("/api/v1/beneficios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveAtualizarBeneficio() throws Exception {
        BeneficioDTO dto = new BeneficioDTO();
        dto.setNome("Beneficio Atualizado");
        dto.setDescricao("Descrição Atualizada");
        dto.setValor(new BigDecimal("1500.00"));
        dto.setAtivo(true);

        mockMvc.perform(put("/api/v1/beneficios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Beneficio Atualizado"))
                .andExpect(jsonPath("$.valor").value(1500.00));
    }

    @Test
    void deveDeletarBeneficio() throws Exception {
        mockMvc.perform(delete("/api/v1/beneficios/1"))
                .andExpect(status().isNoContent());

        // Verifica que foi deletado
        mockMvc.perform(get("/api/v1/beneficios/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveInativarBeneficio() throws Exception {
        mockMvc.perform(patch("/api/v1/beneficios/1/inativar"))
                .andExpect(status().isNoContent());

        // Verifica que foi inativado
        mockMvc.perform(get("/api/v1/beneficios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void deveRealizarTransferenciaComSucesso() throws Exception {
        TransferenciaDTO dto = new TransferenciaDTO();
        dto.setFromId(1L);
        dto.setToId(2L);
        dto.setAmount(new BigDecimal("100.00"));

        mockMvc.perform(post("/api/v1/beneficios/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        // Verifica os saldos após transferência
        mockMvc.perform(get("/api/v1/beneficios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(900.00));

        mockMvc.perform(get("/api/v1/beneficios/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(600.00));
    }

    @Test
    void deveRejeitarTransferenciaComSaldoInsuficiente() throws Exception {
        TransferenciaDTO dto = new TransferenciaDTO();
        dto.setFromId(2L); // Beneficio B tem 500.00
        dto.setToId(1L);
        dto.setAmount(new BigDecimal("600.00")); // Tentando transferir mais que o saldo

        mockMvc.perform(post("/api/v1/beneficios/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("saldo insuficiente")));
    }

    @Test
    void deveRejeitarTransferenciaComValorNegativo() throws Exception {
        TransferenciaDTO dto = new TransferenciaDTO();
        dto.setFromId(1L);
        dto.setToId(2L);
        dto.setAmount(new BigDecimal("-100.00"));

        mockMvc.perform(post("/api/v1/beneficios/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRejeitarTransferenciaEntreOMesmoBeneficio() throws Exception {
        TransferenciaDTO dto = new TransferenciaDTO();
        dto.setFromId(1L);
        dto.setToId(1L); // Mesmo benefício
        dto.setAmount(new BigDecimal("100.00"));

        mockMvc.perform(post("/api/v1/beneficios/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }
}
