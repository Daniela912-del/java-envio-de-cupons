# Envio de Cupons

Aplicação Spring Boot para cadastrar clientes e cupons e registrar envios de cupons. A interface web é servida pela própria aplicação em `http://localhost:8080`.

## Demonstração visual

O frontend está publicado no [GitHub Pages](https://daniela912-del.github.io/Java-envio-de-cupons/). A página usa registros fictícios e serve apenas como prévia visual: formulários e exclusões ficam desativados e nenhuma API ou dado real é acessado. O deploy é feito automaticamente pelo GitHub Actions quando os arquivos em `src/main/resources/static` mudam na branch `main`.

## Requisitos

- Java 25
- Docker com Docker Compose

## Configuração segura

A aplicação lê as credenciais do PostgreSQL das variáveis de ambiente `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD`, e as credenciais de login de `APP_USERNAME` e `APP_PASSWORD`. Para desenvolvimento local, elas podem ser definidas em `.env`, que deve permanecer fora do Git. Não coloque senhas no código, no frontend ou em arquivos versionados. A senha da aplicação é armazenada em memória com hash BCrypt. Em produção, use um gerenciador de segredos e credenciais exclusivas com permissões mínimas.

O `.env` é texto sem criptografia: restrinja o acesso ao computador e não o envie em commits ou mensagens. O arquivo `.env.example` contém apenas valores demonstrativos; copie as variáveis para seu `.env` e substitua os valores de exemplo. Se uma senha real já tiver sido compartilhada ou versionada, troque-a.

As rotas da API exigem login por sessão. Não exponha a aplicação à internet sem HTTPS e sem revisar as configurações de implantação e acesso.

## Executar localmente

Na raiz do repositório, defina em `.env` as variáveis do banco e do login (veja `.env.example`):

```powershell
docker compose up -d postgres
.\gradlew.bat bootRun
```

Abra `http://localhost:8080` e entre com `APP_USERNAME` e `APP_PASSWORD`. O PostgreSQL do Compose é publicado localmente na porta `5433`.

Para compilar e executar todos os testes:

```powershell
.\gradlew.bat build
```

## API

Todas as rotas usam JSON.

| Método | Caminho | Descrição |
|---|---|---|
| `POST` | `/api/clientes` | Cadastrar cliente |
| `GET` | `/api/clientes` | Listar clientes |
| `GET` | `/api/auth/me` | Consultar usuário autenticado |
| `GET` | `/api/auth/csrf` | Obter token CSRF da sessão |
| `GET` | `/api/clientes/{id}` | Buscar cliente por UUID |
| `DELETE` | `/api/clientes/{id}` | Excluir cliente |
| `POST` | `/api/cupons` | Cadastrar cupom |
| `GET` | `/api/cupons` | Listar cupons |
| `GET` | `/api/cupons/{id}` | Buscar cupom por UUID |
| `GET` | `/api/cupons/codigo/{codigo}` | Buscar pelo código |
| `DELETE` | `/api/cupons/{id}` | Excluir cupom |
| `POST` | `/api/envios-cupons` | Registrar envio |
| `GET` | `/api/envios-cupons` | Listar envios |
| `GET` | `/api/envios-cupons/{id}` | Buscar envio por UUID |
| `GET` | `/api/envios-cupons/cliente/{clienteId}` | Listar envios de um cliente |
| `DELETE` | `/api/envios-cupons/{id}` | Excluir envio |

Cadastro de cliente:

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "whatsapp": "11999999999"
}
```

Cadastro de cupom (desconto de 0 a 100; status padrão `RASCUNHO`):

```json
{
  "codigo": "PROMO10",
  "descontoPercentual": 10,
  "status": "ATIVO"
}
```

Registro de envio (exige cliente existente e cupom `ATIVO`):

```json
{
  "clienteId": "UUID_DO_CLIENTE",
  "cupomId": "UUID_DO_CUPOM"
}
```

Erros são retornados como JSON com `status`, `error` e `message`. Os status mais comuns são `400` para entrada inválida, `401` para sessão ausente/expirada, `404` para registro não encontrado e `409` para conflito de estado ou integridade. O login em `/login` cria uma sessão protegida por cookie HttpOnly e as operações de escrita exigem token CSRF.

## Testes

A suíte cobre a inicialização do contexto, validações dos DTOs e regras de negócio de cupons/envios. O banco H2 em memória é usado nos testes; nenhuma instância PostgreSQL é necessária para rodá-los.
