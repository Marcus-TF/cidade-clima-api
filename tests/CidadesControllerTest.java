package com.n703.api;

import com.n703.api.controller.CidadesController;
import com.n703.api.dto.response.CidadeItemDTO;
import com.n703.api.dto.response.CidadesResponse;
import com.n703.api.exception.GlobalExceptionHandler;
import com.n703.api.exception.ServicoExternoException;
import com.n703.api.exception.SiglaUfInvalidaException;
import com.n703.api.exception.UfNaoEncontradaException;
import com.n703.api.service.CidadesService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes automatizados para o endpoint GET /api/v1/cidades/{sigla_uf}
 *
 * Critérios testados:
 *  - Listagem correta de cidades para UF válida (HTTP 200)
 *  - Parâmetro limite funcionando corretamente
 *  - Tratamento de erro para sigla UF inválida (HTTP 400)
 *  - Tratamento de erro para UF não encontrada (HTTP 404)
 *  - Tratamento de erro para serviço externo indisponível (HTTP 503)
 */
@WebMvcTest(CidadesController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("Testes do endpoint /api/v1/cidades")
class CidadesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CidadesService cidadesService;

    @Test
    @DisplayName("Deve retornar HTTP 200 com lista de cidades para UF válida")
    void deveRetornarCidadesParaUfValida() throws Exception {
        // Arrange
        List<CidadeItemDTO> cidades = List.of(
                new CidadeItemDTO("Fortaleza"),
                new CidadeItemDTO("Sobral"),
                new CidadeItemDTO("Caucaia")
        );

        CidadesResponse response = new CidadesResponse();
        response.setUf("CE");
        response.setQuantidadeRetornada(3);
        response.setCidades(cidades);
        response.setConsultadoEm("2025-03-15T14:30:00Z");

        when(cidadesService.buscarCidades("CE", 10)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/v1/cidades/CE"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.uf").value("CE"))
                .andExpect(jsonPath("$.quantidade_retornada").value(3))
                .andExpect(jsonPath("$.cidades").isArray())
                .andExpect(jsonPath("$.cidades[0].nome").value("Fortaleza"))
                .andExpect(jsonPath("$.consultado_em").exists());
    }

    @Test
    @DisplayName("Deve respeitar o parâmetro limite na listagem de cidades")
    void deveRespeitarParametroLimite() throws Exception {
        // Arrange
        List<CidadeItemDTO> cidades = List.of(
                new CidadeItemDTO("Fortaleza"),
                new CidadeItemDTO("Sobral")
        );

        CidadesResponse response = new CidadesResponse();
        response.setUf("CE");
        response.setQuantidadeRetornada(2);
        response.setCidades(cidades);
        response.setConsultadoEm("2025-03-15T14:30:00Z");

        when(cidadesService.buscarCidades("CE", 2)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/v1/cidades/CE?limite=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade_retornada").value(2))
                .andExpect(jsonPath("$.cidades.length()").value(2));
    }

    @Test
    @DisplayName("Deve retornar HTTP 400 para sigla UF inválida (mais de 2 caracteres)")
    void deveRetornar400ParaSiglaUfInvalida() throws Exception {
        // Arrange
        when(cidadesService.buscarCidades("ceara", 10))
                .thenThrow(new SiglaUfInvalidaException("ceara"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/cidades/ceara"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(true))
                .andExpect(jsonPath("$.codigo").value("SIGLA_UF_INVALIDA"))
                .andExpect(jsonPath("$.mensagem").exists())
                .andExpect(jsonPath("$.sigla_uf_informada").value("ceara"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 404 para UF não encontrada")
    void deveRetornar404ParaUfNaoEncontrada() throws Exception {
        // Arrange
        when(cidadesService.buscarCidades("XX", 10))
                .thenThrow(new UfNaoEncontradaException("XX"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/cidades/XX"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value(true))
                .andExpect(jsonPath("$.codigo").value("UF_NAO_ENCONTRADA"))
                .andExpect(jsonPath("$.mensagem").exists())
                .andExpect(jsonPath("$.sigla_uf_informada").value("XX"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 503 quando serviço externo IBGE estiver indisponível")
    void deveRetornar503QuandoIbgeIndisponivel() throws Exception {
        // Arrange
        when(cidadesService.buscarCidades("SP", 10))
                .thenThrow(new ServicoExternoException("IBGE"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/cidades/SP"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.erro").value(true))
                .andExpect(jsonPath("$.codigo").value("SERVICO_EXTERNO_INDISPONIVEL"))
                .andExpect(jsonPath("$.servico").value("IBGE"));
    }
}
