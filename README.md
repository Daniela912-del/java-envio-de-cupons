<div align="center">

<h1>🎟️ Envio de Cupons</h1>

<p><strong>Clientes, ofertas e envios organizados em um só lugar.</strong></p>

<p>
  <img alt="Java 25" src="https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white">
  <img alt="Spring Boot 4.2.0" src="https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white">
  <img alt="PostgreSQL 16" src="https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white">
  <img alt="Gradle" src="https://img.shields.io/badge/Build-Gradle-02303A?logo=gradle&logoColor=white">
</p>

</div>
 [Executar localmente](#-comece-por-aqui) · [Consultar API](#-api-rest)

Aplicação web e API REST para cadastrar clientes, gerenciar cupons de desconto e registrar envios. A interface é servida pelo backend e pode ser acessada localmente em `http://localhost:8080`.

## ✨ Funcionalidades

- **Clientes:** cadastrar, consultar, listar e excluir contatos.
- **Cupons:** definir código, percentual de desconto e status.
- **Envios:** associar cupons ativos aos clientes e consultar o histórico.
- **Segurança:** autenticação por sessão, proteção CSRF e validação dos dados.

## 🖥️ Demonstração

A demonstração no GitHub Pages está temporariamente indisponível: o endereço retorna 404 porque o Pages ainda não foi habilitado para o repositório. Para experimentar a aplicação, siga as instruções de execução local abaixo.

O workflow de publicação está em `.github/workflows/pages.yml`. Depois de habilitar o Pages com a origem **GitHub Actions**, ele publica os arquivos de `src/main/resources/static` quando executado manualmente ou após alterações nessa pasta na branch `main`.

## 🧰 Tecnologias

| Camada | Tecnologias |
|---|---|
| Backend e API | Java 25, Spring Boot 4.2, Spring Web MVC, Spring Security |
| Persistência | Spring Data JPA, PostgreSQL 16 |
| Interface | HTML, CSS e JavaScript servidos pela aplicação Spring Boot |
| Testes | JUnit, Spring Boot Test e H2 em memória |
| Build | Gradle |

## 🚀 Comece por aqui

### Pré-requisitos

- Java 25
- Docker Desktop ou Docker Engine com Docker Compose v2

### 1. Configure o ambiente

Na raiz do projeto, crie seu arquivo local de configuração:

```powershell
Copy-Item .env.example .env
```

Edite `.env` e substitua os valores demonstrativos por credenciais próprias. A senha de acesso (`APP_PASSWORD`) deve ter pelo menos 12 caracteres.

### 2. Inicie o banco e a aplicação

```powershell
docker compose up -d postgres
.\gradlew.bat bootRun
```

Abra [`http://localhost:8080`](http://localhost:8080) e entre com `APP_USERNAME` e `APP_PASSWORD`. O PostgreSQL fica disponível somente na sua máquina, na porta `5433` (porta `5432` dentro do container).

Para parar os serviços do Compose:

```powershell
docker compose down
```

### 3. Execute os testes

```powershell
.\gradlew.bat test
```

Os testes usam H2 em memória; não é necessário iniciar o PostgreSQL.

## 🔌 API REST

Os endpoints recebem e retornam JSON. O login é feito pelo formulário do Spring Security em `/login`; a interface web também é servida pela aplicação.

Todas as rotas em `/api/**` exigem uma sessão autenticada, exceto `GET /api/auth/csrf`, que fornece o token CSRF da sessão. Para operações de escrita, envie o token no cabeçalho indicado pelo campo `headerName` da resposta, junto com o cookie da sessão.

### Endpoints

| Método | Caminho | Descrição |
|---|---|---|
| `POST` | `/api/clientes` | Cadastrar cliente |
| `GET` | `/api/clientes` | Listar clientes |
| `GET` | `/api/clientes/{id}` | Buscar cliente por UUID |
| `DELETE` | `/api/clientes/{id}` | Excluir cliente |
| `POST` | `/api/cupons` | Cadastrar cupom |
| `GET` | `/api/cupons` | Listar cupons |
| `GET` | `/api/cupons/{id}` | Buscar cupom por UUID |
| `GET` | `/api/cupons/codigo/{codigo}` | Buscar cupom pelo código |
| `DELETE` | `/api/cupons/{id}` | Excluir cupom |
| `POST` | `/api/envios-cupons` | Registrar envio |
| `GET` | `/api/envios-cupons` | Listar envios |
| `GET` | `/api/envios-cupons/{id}` | Buscar envio por UUID |
| `GET` | `/api/envios-cupons/cliente/{clienteId}` | Listar envios de um cliente |
| `DELETE` | `/api/envios-cupons/{id}` | Excluir envio |
| `GET` | `/api/auth/me` | Consultar usuário autenticado |
| `GET` | `/api/auth/csrf` | Obter token CSRF da sessão |

### Exemplos de requisição

**Cadastrar cliente**

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "whatsapp": "11999999999"
}
```

**Cadastrar cupom** — o desconto aceita valores de 0 a 100; o status padrão é `RASCUNHO`.

```json
{
  "codigo": "PROMO10",
  "descontoPercentual": 10,
  "status": "ATIVO"
}
```

**Registrar envio** — requer um cliente existente e um cupom com status `ATIVO`.

```json
{
  "clienteId": "UUID_DO_CLIENTE",
  "cupomId": "UUID_DO_CUPOM"
}
```

Erros são retornados em JSON com `status`, `error` e `message`. Os códigos mais comuns são `400` (dados inválidos), `401` (sessão ausente ou expirada), `403` (token CSRF ausente ou inválido), `404` (registro não encontrado) e `409` (conflito de estado ou integridade). Criações retornam `201`; exclusões, `204`. O cookie da sessão é configurado como `HttpOnly`.

## 🔒 Segurança

As credenciais do PostgreSQL vêm de `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD`; o acesso à aplicação usa `APP_USERNAME` e `APP_PASSWORD`. O `.env` é local, está no `.gitignore` e **não deve ser enviado ao Git**.

> O `.env` é texto sem criptografia. Restrinja o acesso ao computador e não compartilhe seu conteúdo. Nunca coloque senhas no código, no frontend ou em arquivos versionados.

A senha de login é mantida em memória com hash BCrypt. Em produção, use um gerenciador de segredos e credenciais exclusivas com permissões mínimas. Se alguma senha real tiver sido compartilhada ou versionada, troque-a. Não exponha a aplicação à internet sem HTTPS e sem revisar as configurações de implantação e controle de acesso.

## 🧪 Testes

A suíte cobre a inicialização do contexto, as validações dos DTOs e as regras de negócio de cupons e envios. O banco H2 em memória é usado nos testes; nenhuma instância PostgreSQL é necessária.
