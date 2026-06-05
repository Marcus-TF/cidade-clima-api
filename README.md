# cidade-clima-api — Dados Climáticos e Geográficos de Cidades Brasileiras

API REST desenvolvida em **Java Spring Boot** para a disciplina de Técnicas de Integração de Sistemas (N703).

## 📋 Sobre o Projeto

Esta API agrega dados de múltiplas fontes públicas para fornecer informações combinadas sobre cidades brasileiras, incluindo dados geográficos e climáticos em tempo real.

### APIs Integradas

| API | Finalidade | Endpoint |
|-----|-----------|---------|
| BrasilAPI CPTEC | Busca de cidade por nome + estado (UF) | `https://brasilapi.com.br/api/cptec/v1/cidade/{nome}` |
| BrasilAPI IBGE | Listagem de municípios por estado | `https://brasilapi.com.br/api/ibge/municipios/v1/{uf}` |
| Open-Meteo Geocoding | Obtenção dinâmica de coordenadas | `https://geocoding-api.open-meteo.com/v1/search` |
| Open-Meteo Forecast | Dados climáticos (temperatura, condição) | `https://api.open-meteo.com/v1/forecast` |

> **Importante:** As coordenadas geográficas são obtidas **dinamicamente** em tempo de execução via Open-Meteo Geocoding. Nenhuma coordenada está fixa no código.

## 🔄 Fluxo de Integração

```
Cliente → API (nome da cidade)
       → BrasilAPI CPTEC (nome + estado)
       → Open-Meteo Geocoding (latitude + longitude)
       → Open-Meteo Forecast (temperatura + condição)
       → Resposta combinada ao cliente
```

## 🚀 Como Executar

### Pré-requisitos
- **Java 17+** instalado
- **Maven 3.6+** instalado (ou use o Maven Wrapper incluído)

### Executar localmente

```bash
# 1. Clonar o repositório
git clone https://github.com/SEU_USUARIO/n703-api.git
cd n703-api

# 2. Executar a aplicação
mvn spring-boot:run
```

A API estará disponível em: **http://localhost:3000**

### Executar os testes

```bash
mvn test
```

### Gerar o JAR executável

```bash
mvn package -DskipTests
java -jar target/api-1.0.0.jar
```

## 📡 Endpoints

### 1. Health Check
```
GET /api/v1/health
```

**Resposta de sucesso (HTTP 200):**
```json
{
  "status": "healthy",
  "versao": "1.0.0",
  "timestamp": "2025-03-15T14:30:00Z"
}
```

---

### 2. Dados Climáticos de uma Cidade
```
GET /api/v1/clima/{nome_cidade}
```

| Parâmetro | Tipo | Obrigatório | Descrição |
|-----------|------|-------------|-----------|
| `nome_cidade` | string | Sim | Nome da cidade (mínimo 2 caracteres) |

**Exemplo:**
```
GET http://localhost:3000/api/v1/clima/Fortaleza
```

**Resposta de sucesso (HTTP 200):**
```json
{
  "nome": "Fortaleza",
  "estado": "CE",
  "clima": {
    "temperatura_min": 24.0,
    "temperatura_max": 32.0,
    "condicao": "Parcialmente nublado",
    "unidades": {
      "temperatura": "°C"
    }
  },
  "consultado_em": "2025-03-15T14:30:00Z"
}
```

**Erros:**
| Código HTTP | Código de Erro | Causa |
|-------------|---------------|-------|
| 400 | `NOME_INVALIDO` | Nome com menos de 2 caracteres |
| 404 | `CIDADE_NAO_ENCONTRADA` | Cidade não existe no CPTEC |
| 503 | `SERVICO_EXTERNO_INDISPONIVEL` | API externa indisponível |

---

### 3. Listagem de Cidades por Estado
```
GET /api/v1/cidades/{sigla_uf}?limite=10
```

| Parâmetro | Tipo | Obrigatório | Default | Descrição |
|-----------|------|-------------|---------|-----------|
| `sigla_uf` | string | Sim | - | Sigla do estado (exatamente 2 letras) |
| `limite` | integer | Não | 10 | Quantidade de cidades (1-100) |

**Exemplo:**
```
GET http://localhost:3000/api/v1/cidades/CE?limite=5
```

**Resposta de sucesso (HTTP 200):**
```json
{
  "uf": "CE",
  "quantidade_retornada": 5,
  "cidades": [
    { "nome": "Abaiara" },
    { "nome": "Acarape" },
    { "nome": "Acaraú" },
    { "nome": "Acopiara" },
    { "nome": "Aiuaba" }
  ],
  "consultado_em": "2025-03-15T14:30:00Z"
}
```

**Erros:**
| Código HTTP | Código de Erro | Causa |
|-------------|---------------|-------|
| 400 | `SIGLA_UF_INVALIDA` | Sigla com comprimento diferente de 2 |
| 404 | `UF_NAO_ENCONTRADA` | Estado não encontrado |
| 503 | `SERVICO_EXTERNO_INDISPONIVEL` | API IBGE indisponível |

## 🧪 Cidades para Teste

| Cidade | UF |
|--------|-----|
| Fortaleza | CE |
| São Paulo | SP |
| Rio de Janeiro | RJ |
| Brasília | DF |
| Salvador | BA |
| Belo Horizonte | MG |
| Curitiba | PR |
| Manaus | AM |

## 📁 Estrutura do Projeto

```
n703-api/
├── README.md                          # Este arquivo
├── INTEGRANTES.md                     # Dados da equipe
├── pom.xml                            # Configuração Maven
├── src/
│   └── main/
│       ├── java/com/n703/api/
│       │   ├── N703ApiApplication.java      # Classe principal
│       │   ├── config/
│       │   │   ├── AppConfig.java           # Bean RestTemplate
│       │   │   └── CorsConfig.java          # Configuração CORS
│       │   ├── controller/
│       │   │   ├── HealthController.java    # GET /api/v1/health
│       │   │   ├── ClimaController.java     # GET /api/v1/clima/{cidade}
│       │   │   └── CidadesController.java   # GET /api/v1/cidades/{uf}
│       │   ├── service/
│       │   │   ├── ClimaService.java        # Lógica de negócio - clima
│       │   │   └── CidadesService.java      # Lógica de negócio - cidades
│       │   ├── client/
│       │   │   ├── BrasilApiClient.java     # Cliente BrasilAPI
│       │   │   └── OpenMeteoClient.java     # Cliente Open-Meteo
│       │   ├── dto/
│       │   │   ├── response/                # DTOs de resposta da API
│       │   │   └── external/               # DTOs das APIs externas
│       │   └── exception/
│       │       ├── *Exception.java          # Exceções de negócio
│       │       └── GlobalExceptionHandler.java
│       └── resources/
│           └── application.properties
├── tests/                             # Testes automatizados
│   ├── ClimaControllerTest.java       # Testes do endpoint clima
│   └── CidadesControllerTest.java     # Testes do endpoint cidades
└── docs/
    └── postman_collection.json        # Coleção Postman
```

## ⚙️ Configurações

A aplicação roda na porta **3000** conforme especificado. Configurações em `src/main/resources/application.properties`.

## 📖 Referências

- [BrasilAPI Docs](https://brasilapi.com.br/docs)
- [Open-Meteo Docs](https://open-meteo.com/en/docs)
- [Open-Meteo Geocoding API](https://open-meteo.com/en/docs/geocoding-api)
- [Spring Boot Docs](https://docs.spring.io/spring-boot/docs/current/reference/html/)
