<div align="center">

<h1>🎟️ Envio de Cupons | API REST com Java, Spring Boot e PostgreSQL</h1>

<p><strong>Clientes, ofertas e envios organizados em um só lugar.</strong></p>

<p>
  <img alt="Java 25" src="https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white">
  <img alt="Spring Boot 4.2.0" src="https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white">
  <img alt="PostgreSQL 16" src="https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white">
  <img alt="Gradle" src="https://img.shields.io/badge/Build-Gradle-02303A?logo=gradle&logoColor=white">
</p>

</div>

Aplicação web e API REST para cadastrar clientes, gerenciar cupons de desconto e enviar ofertas pelo WhatsApp. A interface é servida pelo backend e pode ser acessada localmente em `http://localhost:8080`.

## ✨ Funcionalidades

- **Clientes:** cadastrar, consultar, listar e excluir contatos com registro de autorização para WhatsApp.
- **Cupons:** definir código, percentual de desconto e status.
- **Envios:** enviar cupons ativos pela Meta WhatsApp Cloud API e consultar o histórico.
- **Acessos:** a pessoa administradora pode convidar usuários; cada novo usuário define a própria senha por um link temporário enviado pelo WhatsApp.
- **Segurança:** autenticação por sessão, proteção CSRF e validação dos dados.

## 🖥️ Demonstração

Na tela de acesso, clique em **Testar demonstração** ou abra `/?demo=1` no endereço da aplicação. O painel usa dados fictícios: é possível testar cadastros, cupons e a simulação de envio, mas as alterações não são persistidas e nenhuma mensagem de WhatsApp é enviada. O acesso normal e os dados reais continuam protegidos por login.

## ☁️ Publicação no Vercel e Neon

### Vercel com API serverless e banco Neon

O Vercel publica a interface estática e as funções Node.js da pasta `api`; a API acessa o PostgreSQL do Neon no servidor, sem expor credenciais ao navegador. Conecte este repositório ao Vercel e configure estas variáveis em **Settings → Environment Variables**:

| Variável | Valor |
|---|---|
| `DATABASE_URL` | String de conexão PostgreSQL copiada do botão **Connect** do Neon |
| `SESSION_SECRET` | Segredo aleatório com pelo menos 32 bytes, usado para assinar sessões |
| `APP_USERNAME` | Nome da conta administradora |
| `APP_PASSWORD` | Senha exclusiva da conta administradora, com pelo menos 12 caracteres |
| `APP_PUBLIC_URL` | URL HTTPS pública do projeto Vercel, necessária somente para convites |

As funções inicializam as tabelas necessárias no Neon na primeira chamada. Para usar o envio de cupons pelo WhatsApp, configure também `WHATSAPP_ACCESS_TOKEN`, `WHATSAPP_PHONE_NUMBER_ID` e `WHATSAPP_TEMPLATE_NAME`; para convites, configure `WHATSAPP_INVITE_TEMPLATE_NAME`. Os nomes dos modelos devem corresponder aos aprovados na Meta. Mantenha todas as credenciais somente nas variáveis do Vercel, nunca neste repositório.

Depois de salvar as variáveis, faça um novo deploy e teste `/login`, o login e a criação de um cupom. Não configure `BACKEND_URL`: as rotas `/api/**` são atendidas pelas funções deste repositório. O backend Java continua disponível para execução local conforme as instruções abaixo; o deploy no Vercel usa as funções Node.js.

Se esqueceu a senha do site publicado, não há como recuperá-la: no Vercel, abra **Settings → Environment Variables**, substitua `APP_PASSWORD` por uma nova senha (mínimo de 12 caracteres), salve e faça um novo deploy. Não coloque essa senha no GitHub nem a envie pelo chat.

## 📲 Envio real pelo WhatsApp

O envio usa a Meta WhatsApp Cloud API por meio de um modelo aprovado. No deploy Vercel, configure `WHATSAPP_ACCESS_TOKEN`, `WHATSAPP_PHONE_NUMBER_ID` e `WHATSAPP_TEMPLATE_NAME`; opcionalmente, defina `WHATSAPP_TEMPLATE_LANGUAGE` (padrão `pt_BR`) e `WHATSAPP_API_VERSION` (padrão `v25.0`). Crie e aprove na Meta um modelo com três parâmetros de corpo, nesta ordem: nome do cliente, código do cupom e percentual do desconto. O telefone deve ser brasileiro com DDD; o sistema acrescenta o DDI `55` quando necessário. O formulário exige que o responsável confirme que o cliente autorizou receber ofertas, e a API bloqueia envios sem esse opt-in.

Envie mensagens somente a contatos que deram consentimento para receber comunicações no WhatsApp. O histórico fica como `ENVIADO` quando a Meta aceita a solicitação e `FALHA` quando a chamada é recusada ou não está configurada; `ENVIADO` não significa confirmação de leitura ou entrega final.

A conta `APP_USERNAME` é a administradora e é a única que pode convidar novos usuários pela aba **Acessos**. A pessoa convidada precisa autorizar o recebimento do convite: a aplicação envia um link de configuração por um modelo aprovado, com parâmetros de corpo para nome de usuário e link. Configure `WHATSAPP_INVITE_TEMPLATE_NAME` (e opcionalmente `WHATSAPP_INVITE_TEMPLATE_LANGUAGE`) e `APP_PUBLIC_URL`; o link expira em 30 minutos, só pode ser usado uma vez e permite que a pessoa escolha a própria senha. A senha nunca é enviada pelo WhatsApp.

## 🧰 Tecnologias

| Camada | Tecnologias |
|---|---|
| Backend e API | Java 25/Spring Boot local; Node.js 22 e Vercel Functions no deploy |
| Persistência | Spring Data JPA local; PostgreSQL no Neon para o deploy |
| Interface | HTML, CSS e JavaScript servidos pelo Spring Boot local ou pelo Vercel |
| Testes | JUnit, Spring Boot Test, H2 em memória e Node.js test runner |
| Build | Gradle e npm |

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

Se esqueceu a senha local, não é possível recuperá-la: substitua o valor de `APP_PASSWORD` no `.env` por uma nova senha e reinicie a aplicação. Essa alteração vale apenas para sua máquina; não compartilhe nem envie o `.env` ao GitHub.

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

Os endpoints recebem e retornam JSON. Na execução local, o Spring Security fornece o formulário em `/login`; no Vercel, a página estática `login.html` usa as funções Node.js e cookies assinados. Ambas as implementações usam proteção CSRF e as mesmas rotas de dados.

As rotas de dados em `/api/**` exigem uma sessão autenticada. `GET /api/auth/csrf`, `POST /api/auth/login` e `POST /api/auth/activate` são públicas; operações de escrita exigem o token CSRF retornado em `headerName`. O Vercel encaminha `POST /logout` à função que encerra a sessão; na execução local, essa rota é atendida pelo Spring Security.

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
| `POST` | `/api/envios-cupons` | Enviar cupom pelo WhatsApp e registrar o resultado |
| `GET` | `/api/envios-cupons` | Listar envios |
| `GET` | `/api/envios-cupons/{id}` | Buscar envio por UUID |
| `GET` | `/api/envios-cupons/cliente/{clienteId}` | Listar envios de um cliente |
| `DELETE` | `/api/envios-cupons/{id}` | Excluir envio |
| `GET` | `/api/auth/me` | Consultar usuário autenticado |
| `GET` | `/api/auth/csrf` | Obter token CSRF da sessão |
| `POST` | `/api/auth/login` | Criar sessão no deploy Vercel |
| `POST` | `/logout` | Encerrar a sessão |
| `POST` | `/api/auth/invitations` | (Administradora) Enviar convite de acesso pelo WhatsApp |
| `POST` | `/api/auth/activate` | Definir senha com um convite válido de uso único |

### Exemplos de requisição

**Cadastrar cliente**

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "whatsapp": "11999999999",
  "whatsappOptIn": true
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

**Enviar cupom** — requer um cliente existente com `whatsappOptIn: true`, um cupom `ATIVO` e a integração Meta configurada.

```json
{
  "clienteId": "UUID_DO_CLIENTE",
  "cupomId": "UUID_DO_CUPOM"
}
```

Erros são retornados em JSON com `status`, `error` e `message`. Os códigos mais comuns são `400` (dados inválidos), `401` (sessão ausente ou expirada), `403` (token CSRF ausente ou inválido), `404` (registro não encontrado) e `409` (conflito de estado ou integridade). Criações retornam `201`; exclusões, `204`. O cookie da sessão é configurado como `HttpOnly`.

## 🔒 Segurança

Na execução local, as credenciais do PostgreSQL vêm de `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD`. No Vercel, use `DATABASE_URL` e `SESSION_SECRET` nas variáveis do projeto; `APP_USERNAME` e `APP_PASSWORD` configuram a conta administradora. O `.env` é local, está no `.gitignore` e **não deve ser enviado ao Git**.

> O `.env` é texto sem criptografia. Restrinja o acesso ao computador e não compartilhe seu conteúdo. Nunca coloque senhas no código, no frontend ou em arquivos versionados.

A senha da conta administradora vem de `APP_PASSWORD`; senhas de usuários convidados são armazenadas no banco somente com hash BCrypt. Em produção, use um gerenciador de segredos e credenciais exclusivas com permissões mínimas. Se alguma senha real tiver sido compartilhada ou versionada, troque-a. Não exponha a aplicação à internet sem HTTPS e sem revisar as configurações de implantação e controle de acesso.

## 🧪 Testes

A suíte Java cobre a inicialização do contexto, as validações dos DTOs e as regras de negócio de cupons e envios; o banco H2 em memória dispensa PostgreSQL. Os testes da API Node.js podem ser executados com `npm test` usando Node.js 22 ou superior.
