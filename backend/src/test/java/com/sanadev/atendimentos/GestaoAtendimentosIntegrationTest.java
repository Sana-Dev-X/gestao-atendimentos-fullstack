package com.sanadev.atendimentos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GestaoAtendimentosIntegrationTest {
    @Autowired MockMvc mvc;

    @Test void exigeAutenticacao() throws Exception {
        mvc.perform(get("/api/clientes")).andExpect(status().isUnauthorized());
    }

    @Test void listaDadosDemonstrativos() throws Exception {
        mvc.perform(get("/api/clientes").with(httpBasic("admin", "admin123")))
            .andExpect(status().isOk()).andExpect(jsonPath("$[?(@.email == 'marina@exemplo.test')]").exists());
        mvc.perform(get("/api/dashboard").with(httpBasic("admin", "admin123")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalClientes").isNumber());
    }

    @Test void criaClienteEValidaEmailDuplicado() throws Exception {
        String json = "{\"nome\":\"Pessoa Teste\",\"email\":\"teste@exemplo.test\",\"telefone\":\"11999990000\"}";
        mvc.perform(post("/api/clientes").with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.nome").value("Pessoa Teste"));
        mvc.perform(post("/api/clientes").with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test void agendaAtendimentoFuturo() throws Exception {
        String data = LocalDateTime.now().plusDays(5).withNano(0).toString();
        String json = "{\"clienteId\":1,\"profissionalId\":1,\"dataHora\":\"" + data + "\",\"motivo\":\"Consulta de retorno\",\"valor\":200}";
        mvc.perform(post("/api/atendimentos").with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("AGENDADO"));
    }

    @Test void rejeitaAtendimentoNoPassado() throws Exception {
        String data = LocalDateTime.now().minusDays(1).withNano(0).toString();
        String json = "{\"clienteId\":1,\"profissionalId\":1,\"dataHora\":\"" + data + "\",\"motivo\":\"Data inválida\",\"valor\":200}";
        mvc.perform(post("/api/atendimentos").with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test void atualizaProfissionalEAlternaStatus() throws Exception {
        String criacao = "{\"nome\":\"Profissional Edição\",\"especialidade\":\"Terapia\"}";
        String resposta = mvc.perform(post("/api/profissionais").with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON).content(criacao))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(resposta).get("id").asLong();

        String inativacao = "{\"nome\":\"  Profissional Atualizado  \",\"especialidade\":\"  Psicologia  \",\"ativo\":false}";
        mvc.perform(put("/api/profissionais/" + id).with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON).content(inativacao))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Profissional Atualizado"))
            .andExpect(jsonPath("$.especialidade").value("Psicologia"))
            .andExpect(jsonPath("$.ativo").value(false));

        String reativacao = "{\"nome\":\"Profissional Atualizado\",\"especialidade\":\"Psicologia\",\"ativo\":true}";
        mvc.perform(put("/api/profissionais/" + id).with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON).content(reativacao))
            .andExpect(status().isOk()).andExpect(jsonPath("$.ativo").value(true));

        mvc.perform(put("/api/profissionais/" + id).with(httpBasic("admin", "admin123")).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Profissional Atualizado\",\"especialidade\":\"Psicologia\"}"))
            .andExpect(status().isBadRequest());
    }
}
