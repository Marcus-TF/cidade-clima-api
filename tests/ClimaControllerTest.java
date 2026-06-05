package com.n703.api;

import com.n703.api.controller.ClimaController;
import com.n703.api.dto.response.ClimaDadosDTO;
import com.n703.api.dto.response.ClimaResponse;
import com.n703.api.dto.response.UnidadesDTO;
import com.n703.api.exception.CidadeNaoEncontradaException;
import com.n703.api.exception.GlobalExceptionHandler;
import com.n703.api.exception.NomeInvalidoException;
import com.n703.api.exception.ServicoExternoException;
import com.n703.api.service.ClimaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes automatizados para o endpoint GET /api/v1/clima/{nome_cidade}
 *
 * Critérios testados:
 *  - Resposta correta para cidade válida (HTTP 200)
 *  - Tratamento de erro para cidade não encontrada (HTTP 404)
 *  - Tratamento de erro para nome inválido (HTTP 400)
 *  - Tratamento de erro para serviço externo indisponível (HTTP 503)
 */
@WebMvcTest(ClimaController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("Testes do endpoint /api/v1/clima")
class ClimaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClimaService climaService;

    @Test
    @DisplayName("Deve retornar HTTP 200 com dados climáticos para cidade válida")
    void deveRetornarClimaParaCidadeValida() throws Exception {
        // Arrange
        UnidadesDTO unidades = new UnidadesDTO();
        unidades.setTemperatura("°C");

        ClimaDadosDTO climaDados = new ClimaDadosDTO();
        climaDados.setTemperaturaMin(24.0);
        climaDados.setTemperaturaMax(32.0);
        climaDados.setCondicao("Parcialmente nublado");
        climaDados.setUnidades(unidades);

        ClimaResponse response = new ClimaResponse();
        response.setNome("Fortaleza");
        response.setEstado("CE");
        response.setClima(climaDados);
        response.setConsultadoEm("2025-03-15T14:30:00Z");

        when(climaService.buscarClima("Fortaleza")).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/api/v1/clima/Fortaleza"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.nome").value("Fortaleza"))
                .andExpect(jsonPath("$.estado").value("CE"))
                .andExpect(jsonPath("$.clima.temperatura_min").value(24.0))
                .andExpect(jsonPath("$.clima.temperatura_max").value(32.0))
                .andExpect(jsonPath("$.clima.condicao").exists())
                .andExpect(jsonPath("$.clima.unidades.temperatura").value("°C"))
                .andExpect(jsonPath("$.consultado_em").exists());
    }

    @Test
    @DisplayName("Deve retornar HTTP 404 para cidade não encontrada")
    void deveRetornar404ParaCidadeNaoEncontrada() throws Exception {
        // Arrange
        when(climaService.buscarClima("CidadeInexistente"))
                .thenThrow(new CidadeNaoEncontradaException("CidadeInexistente"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/clima/CidadeInexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value(true))
                .andExpect(jsonPath("$.codigo").value("CIDADE_NAO_ENCONTRADA"))
                .andExpect(jsonPath("$.mensagem").exists())
                .andExpect(jsonPath("$.nome_informado").value("CidadeInexistente"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 400 para nome de cidade com menos de 2 caracteres")
    void deveRetornar400ParaNomeInvalido() throws Exception {
        // Arrange
        when(climaService.buscarClima("X"))
                .thenThrow(new NomeInvalidoException("X"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/clima/X"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(true))
                .andExpect(jsonPath("$.codigo").value("NOME_INVALIDO"))
                .andExpect(jsonPath("$.mensagem").exists())
                .andExpect(jsonPath("$.nome_informado").value("X"));
    }

    @Test
    @DisplayName("Deve retornar HTTP 503 quando serviço externo estiver indisponível")
    void deveRetornar503QuandoServicoExternoIndisponivel() throws Exception {
        // Arrange
        when(climaService.buscarClima("Fortaleza"))
                .thenThrow(new ServicoExternoException("CPTEC"));

        // Act & Assert
        mockMvc.perform(get("/api/v1/clima/Fortaleza"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.erro").value(true))
                .andExpect(jsonPath("$.codigo").value("SERVICO_EXTERNO_INDISPONIVEL"))
                .andExpect(jsonPath("$.servico").value("CPTEC"));
    }
}
