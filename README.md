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

A demonstração no GitHub Pages está temporariamente indisponível: o endereço retorna 404 porque o Pages ainda não foi habilitado para o repositório. Para experimentar a aplicação, siga as instruções de execução local abaixo.

O workflow de publicação está em `.github/workflows/pages.yml`. Depois de habilitar o Pages com a origem **GitHub Actions**, ele publica os arquivos de `src/main/resources/static` quando executado manualmente ou após alterações nessa pasta na branch `main`.

## ☁️ Publicação no Railway, Render e Vercel

### Railway

O Railway detecta o `Dockerfile` da raiz e fornece a variável `PORT`, já usada pela aplicação. Crie um projeto conectado à branch `main` deste repositório e adicione um serviço PostgreSQL ao mesmo projeto. No serviço da aplicação, configure estas referências para o serviço de banco (substitua `Postgres` pelo nome exato do serviço, se for diferente):

| Variável no serviço da aplicação | Valor |
|---|---|
| `PGHOST` | `${{Postgres.PGHOST}}` |
| `PGPORT` | `${{Postgres.PGPORT}}` |
| `PGDATABASE` | `${{Postgres.PGDATABASE}}` |
| `PGUSER` | `${{Postgres.PGUSER}}` |
| `PGPASSWORD` | `${{Postgres.PGPASSWORD}}` |

Defina também `APP_USERNAME` e `APP_PASSWORD` (mínimo de 12 caracteres) para a conta administradora, e `SESSION_COOKIE_SECURE=true` para usar o cookie de sessão com HTTPS. Configure `WHATSAPP_ACCESS_TOKEN`, `WHATSAPP_PHONE_NUMBER_ID` e `WHATSAPP_TEMPLATE_NAME` somente se for usar o envio de cupons. Para convidar usuários, configure também `APP_PUBLIC_URL` com a URL HTTPS pública e `WHATSAPP_INVITE_TEMPLATE_NAME` com o nome de um modelo aprovado para convites. A aplicação aceita as variáveis nativas `PG*`; se `POSTGRES_*` ou `SPRING_DATASOURCE_URL` também estiverem definidas, elas têm prioridade e precisam apontar ao mesmo banco. Configure referências e segredos somente no painel do Railway, nunca neste repositório.

Após o deploy, gere um domínio público nas configurações de rede do serviço web e teste o login. A rota `/` serve a interface e pode ser usada como health check.

### Render e Vercel

O Vercel publica a interface estática definida em `vercel.json`; ele não executa esta API Java nem hospeda o PostgreSQL. O `Dockerfile` e `render.yaml` preparam o backend Spring Boot para o Render. O Blueprint cria somente o serviço web: crie o PostgreSQL no Render separadamente, escolhendo um plano e uma região adequados, para não provisionar um recurso com custo sem sua confirmação. Confira os limites, a retenção dos dados e os custos do plano antes de cadastrar dados reais. No plano gratuito, o backend suspende após 15 minutos sem tráfego e pode levar cerca de um minuto para reativar; o PostgreSQL gratuito expira após 30 dias. Para uso real contínuo e dados de clientes, escolha planos com disponibilidade e retenção adequadas.

Crie primeiro o PostgreSQL no Render e depois crie um Blueprint a partir deste repositório. Nos campos solicitados pelo Blueprint, use o host interno, a porta (`5432`), o nome do banco, usuário e senha fornecidos pelo PostgreSQL do Render. Informe também `APP_USERNAME`, `APP_PASSWORD` (mínimo de 12 caracteres), `APP_PUBLIC_URL` (URL HTTPS pública da interface), `WHATSAPP_ACCESS_TOKEN`, `WHATSAPP_PHONE_NUMBER_ID`, `WHATSAPP_TEMPLATE_NAME` e, se for usar convites, `WHATSAPP_INVITE_TEMPLATE_NAME`; os valores com `sync: false` são configurados no Render e não ficam salvos neste repositório. O Render fornece `PORT`; `SESSION_COOKIE_SECURE` e as configurações padrão do modelo já estão no Blueprint.

Após o backend ficar disponível, copie sua URL HTTPS pública (sem barra final) para `BACKEND_URL` nas variáveis do projeto Vercel e faça novo deploy. O Vercel encaminha `/api/**`, `/login` e `/logout` para o backend, mantendo a interface e a sessão no mesmo domínio. Se usar convites com o Vercel, configure também `APP_PUBLIC_URL` no backend com o domínio HTTPS do projeto Vercel; assim o link enviado abre a página estática e encaminha a ativação ao backend. Nunca coloque o token da Meta no Vercel.

## 📲 Envio real pelo WhatsApp

O envio usa a Meta WhatsApp Cloud API por meio de um modelo aprovado. Configure no backend `WHATSAPP_ACCESS_TOKEN`, `WHATSAPP_PHONE_NUMBER_ID` e `WHATSAPP_TEMPLATE_NAME`; opcionalmente, defina `WHATSAPP_TEMPLATE_LANGUAGE` (padrão `pt_BR`) e `WHATSAPP_API_VERSION` (padrão `v25.0`). Crie e aprove na Meta um modelo com três parâmetros de corpo, nesta ordem: nome do cliente, código do cupom e percentual do desconto. O telefone deve ser brasileiro com DDD; o sistema acrescenta o DDI `55` quando necessário. O formulário exige que o responsável confirme que o cliente autorizou receber ofertas, e o backend bloqueia envios sem esse opt-in.

Envie mensagens somente a contatos que deram consentimento para receber comunicações no WhatsApp. O histórico fica como `ENVIADO` quando a Meta aceita a solicitação e `FALHA` quando a chamada é recusada ou não está configurada; `ENVIADO` não significa confirmação de leitura ou entrega final.

A conta `APP_USERNAME` é a administradora e é a única que pode convidar novos usuários pela aba **Acessos**. A pessoa convidada precisa autorizar o recebimento do convite: a aplicação envia um link de configuração por um modelo aprovado, com parâmetros de corpo para nome de usuário e link. Configure `WHATSAPP_INVITE_TEMPLATE_NAME` (e opcionalmente `WHATSAPP_INVITE_TEMPLATE_LANGUAGE`) e `APP_PUBLIC_URL`; o link expira em 30 minutos, só pode ser usado uma vez e permite que a pessoa escolha a própria senha. A senha nunca é enviada pelo WhatsApp.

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
| `POST` | `/api/envios-cupons` | Enviar cupom pelo WhatsApp e registrar o resultado |
| `GET` | `/api/envios-cupons` | Listar envios |
| `GET` | `/api/envios-cupons/{id}` | Buscar envio por UUID |
| `GET` | `/api/envios-cupons/cliente/{clienteId}` | Listar envios de um cliente |
| `DELETE` | `/api/envios-cupons/{id}` | Excluir envio |
| `GET` | `/api/auth/me` | Consultar usuário autenticado |
| `GET` | `/api/auth/csrf` | Obter token CSRF da sessão |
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

As credenciais do PostgreSQL vêm de `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD`; o acesso à aplicação usa `APP_USERNAME` e `APP_PASSWORD`. O `.env` é local, está no `.gitignore` e **não deve ser enviado ao Git**.

> O `.env` é texto sem criptografia. Restrinja o acesso ao computador e não compartilhe seu conteúdo. Nunca coloque senhas no código, no frontend ou em arquivos versionados.

A senha da conta administradora vem de `APP_PASSWORD`; senhas de usuários convidados são armazenadas no banco somente com hash BCrypt. Em produção, use um gerenciador de segredos e credenciais exclusivas com permissões mínimas. Se alguma senha real tiver sido compartilhada ou versionada, troque-a. Não exponha a aplicação à internet sem HTTPS e sem revisar as configurações de implantação e controle de acesso.

## 🧪 Testes

A suíte cobre a inicialização do contexto, as validações dos DTOs e as regras de negócio de cupons e envios. O banco H2 em memória é usado nos testes; nenhuma instância PostgreSQL é necessária.
