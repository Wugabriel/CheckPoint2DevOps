# DimDim API — Checkpoint 2 | DevOps Tools & Cloud Computing | FIAP

API REST em Java Spring Boot para gerenciamento de Clientes e Transações DimDim, com deploy no Azure Web App e banco Azure SQL Server.

---

## Integrantes do Grupo

| Nome | RM |
|------|----|
| Gabriel Wu Castro | 560210 |
| Fábio Henrique de Souza Eduardo | 560416 |
| Renato Kenji Sugaki | 559810 |

---

## Tecnologias

- Java 17
- Spring Boot 3.2
- Spring Data JPA
- Azure SQL Server (PaaS)
- Azure App Service (Web App)
- Azure Application Insights

---

## Estrutura das Tabelas

- **TB_CLIENTE** (master): cadastro de clientes
- **TB_TRANSACAO** (detail): transações vinculadas a um cliente via FK

O DDL completo está em [`schema.sql`](./schema.sql).

---

## Como implantar na Azure (How-to)

### Pré-requisitos

- Conta Azure ativa
- Azure CLI instalado
- Java 17 + Maven instalados
- IntelliJ IDEA ou VS Code com Azure Plugin

---

### Passo 1 — Criar o Banco de Dados Azure SQL

```bash
# Login na Azure
az login

# Criar Resource Group
az group create --name rg-dimdim --location brazilsouth

# Criar SQL Server
az sql server create \
  --name sql-dimdim \
  --resource-group rg-dimdim \
  --location brazilsouth \
  --admin-user admindimdim \
  --admin-password SenhaForte@123

# Liberar acesso para serviços Azure
az sql server firewall-rule create \
  --resource-group rg-dimdim \
  --server sql-dimdim \
  --name AllowAzureServices \
  --start-ip-address 0.0.0.0 \
  --end-ip-address 0.0.0.0

# Criar Database
az sql db create \
  --resource-group rg-dimdim \
  --server sql-dimdim \
  --name dimdim_db \
  --service-objective S0
```

---

### Passo 2 — Executar o DDL no banco

Conecte no banco pelo Azure Portal (Query Editor) ou Azure Data Studio e execute o conteúdo do arquivo [`schema.sql`](./schema.sql).

---

### Passo 3 — Criar Application Insights

```bash
az monitor app-insights component create \
  --app ai-dimdim \
  --resource-group rg-dimdim \
  --location brazilsouth \
  --kind web
```

Copie a **Instrumentation Key** gerada e cole em `application.properties`:

```
azure.application-insights.instrumentation-key=SUA_KEY_AQUI
```

---

### Passo 4 — Configurar application.properties

Edite `src/main/resources/application.properties` com os dados reais:

```properties
spring.datasource.url=jdbc:sqlserver://sql-dimdim.database.windows.net:1433;database=dimdim_db;encrypt=true;trustServerCertificate=false;loginTimeout=30;
spring.datasource.username=admindimdim
spring.datasource.password=SenhaForte@123
azure.application-insights.instrumentation-key=SUA_KEY_AQUI
```

---

### Passo 5 — Build do projeto

```bash
mvn clean package -DskipTests
```

O JAR será gerado em `target/dimdim-api.jar`.

---

### Passo 6 — Deploy via Azure CLI

```bash
# Criar App Service Plan
az appservice plan create \
  --name plan-dimdim \
  --resource-group rg-dimdim \
  --sku B1 \
  --is-linux

# Criar Web App (Java 17)
az webapp create \
  --resource-group rg-dimdim \
  --plan plan-dimdim \
  --name app-dimdim \
  --runtime "JAVA:17-java17"

# Deploy do JAR
az webapp deploy \
  --resource-group rg-dimdim \
  --name app-dimdim \
  --src-path target/dimdim-api.jar \
  --type jar
```

---

### Passo 7 — Verificar o deploy

Acesse: `https://app-dimdim.azurewebsites.net/api/clientes`

---

### Deploy via IntelliJ (alternativa)

1. Instale o plugin **Azure Toolkit for IntelliJ**
2. `View > Tool Windows > Azure Explorer`
3. Faça login na conta Azure
4. Clique com botão direito no projeto > **Azure > Deploy to Azure Web Apps**
5. Configure o App Service e clique em **Run**

---

## Endpoints da API

### Clientes

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/clientes` | Lista todos os clientes |
| GET | `/api/clientes/{id}` | Busca cliente por ID |
| POST | `/api/clientes` | Cria novo cliente |
| PUT | `/api/clientes/{id}` | Atualiza cliente |
| DELETE | `/api/clientes/{id}` | Remove cliente |

### Transações

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/transacoes` | Lista todas as transações |
| GET | `/api/transacoes/{id}` | Busca transação por ID |
| GET | `/api/transacoes/cliente/{clienteId}` | Transações por cliente |
| POST | `/api/transacoes` | Cria nova transação |
| PUT | `/api/transacoes/{id}` | Atualiza transação |
| DELETE | `/api/transacoes/{id}` | Remove transação |

Exemplos de JSON para cada operação estão em [`requests.json`](./requests.json).

---

## Monitoração com Application Insights

Após o deploy, acesse o recurso `ai-dimdim` no Azure Portal para visualizar:
- Requisições HTTP (Live Metrics)
- Falhas e exceções
- Tempo de resposta dos endpoints
