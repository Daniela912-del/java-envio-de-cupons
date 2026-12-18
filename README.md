Minha sugestão: mantenha esse README no repositório. Ele apresenta o projeto de maneira mais profissional para recrutadores e desenvolvedores que visitarem seu GitHub. Também deixa claro que a demonstração visual é separada do backend real.

ainda está feio passa o codico
Agora vamos deixar com visual de README profissional de portfólio, usando HTML e Markdown, com banner, cards, badges, tecnologias e seções organizadas.

Copie o código abaixo e cole no README.md do GitHub.

<div align="center">

# 🎟️ Envio de Cupons

### Sistema de gerenciamento de clientes, cupons e envios

Uma aplicação backend desenvolvida com Java e Spring Boot, com API REST, autenticação e persistência de dados.

<br>

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-Framework-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-Build-02303A?style=for-the-badge&logo=gradle&logoColor=white)

<br>

[🚀 Demonstração visual](https://daniela912-del.github.io/Java-envio-de-cupons/)
&nbsp; • &nbsp;
[💻 Repositório](https://github.com/Daniela912-del/Java-envio-de-cupons)

</div>

---

## 📌 Sobre o projeto

O **Envio de Cupons** é uma aplicação desenvolvida para gerenciar clientes, cadastrar cupons personalizados e registrar o envio de ofertas.

O sistema possui uma API REST construída com Spring Boot, banco de dados PostgreSQL e autenticação por sessão.

### 🎯 Objetivos

- Desenvolver uma API REST com Java.
- Aplicar regras de negócio.
- Trabalhar com persistência de dados.
- Implementar autenticação e segurança.
- Desenvolver testes automatizados.
- Praticar integração entre backend e frontend.

---

## ✨ Funcionalidades

<table>
<tr>
<td width="50%">

### 👥 Clientes

- Cadastro de clientes
- Listagem de clientes
- Consulta por UUID
- Exclusão de registros

</td>
<td width="50%">

### 🎟️ Cupons

- Cadastro de cupons
- Desconto percentual
- Controle de status
- Busca por código
- Exclusão de registros

</td>
</tr>
<tr>
<td width="50%">

### 📩 Envios

- Registro de envios
- Associação entre cliente e cupom
- Validação de cliente existente
- Validação de cupom ativo
- Histórico de envios

</td>
<td width="50%">

### 🔐 Segurança

- Autenticação por sessão
- Hash de senha com BCrypt
- Cookie HttpOnly
- Proteção CSRF
- Credenciais por variáveis de ambiente

</td>
</tr>
</table>

---

## 🛠️ Tecnologias

<div align="center">

| Tecnologia | Utilização |
|:---:|---|
| ☕ Java 25 | Linguagem principal |
| 🌱 Spring Boot | Desenvolvimento backend |
| 🔐 Spring Security | Autenticação e segurança |
| 🗄️ PostgreSQL | Banco de dados relacional |
| 🐳 Docker | Ambiente do banco de dados |
| ⚙️ Gradle | Gerenciamento e build |
| 🧪 JUnit | Testes automatizados |
| 🔄 H2 | Banco em memória para testes |
| 🚀 GitHub Actions | Automação do deploy |

</div>

---

## 🖥️ Demonstração visual

<div align="center">

### Acesse a prévia da interface

[![GitHub Pages](https://img.shields.io/badge/ACESSAR_DEMONSTRAÇÃO-6D28D9?style=for-the-badge&logo=github&logoColor=white)](https://daniela912-del.github.io/Java-envio-de-cupons/)

</div>

A demonstração utiliza registros fictícios e apresenta somente a interface visual.

- Os formulários estão desativados.
- As exclusões estão desativadas.
- Não existe conexão com a API ou com dados reais.

O deploy é realizado automaticamente pelo GitHub Actions quando os arquivos de `src/main/resources/static` são alterados na branch `main`.

A aplicação completa é executada localmente em `http://localhost:8080`.

---

## ⚙️ Como executar

### Pré-requisitos

- Java 25
- Docker Desktop
- Docker Compose

### 1. Configurar variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto, utilizando `.env.example` como referência.

Configure:

```env
POSTGRES_DB=seu_banco
POSTGRES_USER=seu_usuario
POSTGRES_PASSWORD=sua_senha

APP_USERNAME=seu_login
APP_PASSWORD=sua_senha
```

**Importante:** não envie o arquivo `.env` para o GitHub. Ele contém credenciais em texto sem criptografia. Em produção, utilize um gerenciador de segredos.

### 2. Iniciar o PostgreSQL

```powershell
docker compose up -d postgres
```

### 3. Executar a aplicação

```powershell
.\gradlew.bat bootRun
```

### 4. Acessar

```text
http://localhost:8080
```

Entre com o usuário e a senha configurados nas variáveis `APP_USERNAME` e `APP_PASSWORD`.

**Porta local do PostgreSQL:** `5433`.

### 5. Executar os testes e compilar

```powershell
.\gradlew.bat build
```

---

## 📡 Endpoints da API

Todas as rotas utilizam JSON e exigem autenticação por sessão.

<details>
<summary><strong>👥 Clientes</strong></summary>

| Método | Endpoint | Descrição |
|:---:|---|---|
| POST | `/api/clientes` | Cadastrar cliente |
| GET | `/api/clientes` | Listar clientes |
| GET | `/api/clientes/{id}` | Buscar por UUID |
| DELETE | `/api/clientes/{id}` | Excluir cliente |

</details>

<details>
<summary><strong>🎟️ Cupons</strong></summary>

| Método | Endpoint | Descrição |
|:---:|---|---|
| POST | `/api/cupons` | Cadastrar cupom |
| GET | `/api/cupons` | Listar cupons |
| GET | `/api/cupons/{id}` | Buscar por UUID |
| GET | `/api/cupons/codigo/{codigo}` | Buscar por código |
| DELETE | `/api/cupons/{id}` | Excluir cupom |

</details>

<details>
<summary><strong>📩 Envios de cupons</strong></summary>

| Método | Endpoint | Descrição |
|:---:|---|---|
| POST | `/api/envios-cupons` | Registrar envio |
| GET | `/api/envios-cupons` | Listar envios |
| GET | `/api/envios-cupons/{id}` | Buscar por UUID |
| GET | `/api/envios-cupons/cliente/{clienteId}` | Envios por cliente |
| DELETE | `/api/envios-cupons/{id}` | Excluir envio |

</details>

<details>
<summary><strong>🔐 Autenticação</strong></summary>

| Método | Endpoint | Descrição |
|:---:|---|---|
| GET | `/api/auth/me` | Usuário autenticado |
| GET | `/api/auth/csrf` | Token CSRF da sessão |

</details>

---

## 📝 Exemplos de requisições

**Cadastrar cliente**

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "whatsapp": "11999999999"
}
```

**Cadastrar cupom**

```json
{
  "codigo": "PROMO10",
  "descontoPercentual": 10,
  "status": "ATIVO"
}
```

**Registrar envio**

```json
{
  "clienteId": "UUID_DO_CLIENTE",
  "cupomId": "UUID_DO_CUPOM"
}
```

---

## 🧪 Testes automatizados

A suíte de testes contempla:

- Inicialização do contexto Spring.
- Validações dos DTOs.
- Regras de negócio de cupons.
- Regras de negócio de envios.

Os testes utilizam H2 em memória, sem necessidade de iniciar o PostgreSQL.

Para executar:

```powershell
.\gradlew.bat test
```

---

## ⚠️ Tratamento de erros

| HTTP | Descrição |
|:---:|---|
| `400` | Dados inválidos |
| `401` | Sessão ausente ou expirada |
| `404` | Registro não encontrado |
| `409` | Conflito de estado ou integridade |

As respostas são retornadas em JSON com `status`, `error` e `message`.

---

<div align="center">

## 👩‍💻 Desenvolvido por

### Daniela Menezes Guimarães

**Java Júnior | Analista de Sistemas Júnior**

[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Daniela912-del)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://linkedin.com/in/danielamenezesguimar%C3%A3es/)

<sub>Projeto desenvolvido para aprendizado prático e construção de portfólio em desenvolvimento backend Java.</sub>

</div>




 
