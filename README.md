# Sistema de Chamados do IFRN — API REST v2

API acadêmica de suporte ao IFRN, organizada em Controller, Service e Repository. A versão 2 mantém os requisitos funcionais da primeira etapa e acrescenta DTOs, MapStruct, autenticação JWT e autorização.

## Tecnologias

Java 21, Spring Boot 4.2.0, Maven, Spring MVC, Spring Data JPA, PostgreSQL 17, Flyway, Bean Validation, MapStruct 1.6.3, Spring Security, JJWT e Docker Compose.

## Executar

Com Docker Desktop aberto (ou Docker Engine e Compose), na raiz do projeto:

```bash
docker compose up --build
```

Aguarde a mensagem de inicialização do Spring Boot. A API usa `http://localhost:8080`. Não é uma aplicação com interface web: use Postman ou Insomnia e importe a coleção `Chamados_IFRN.postman_collection.json`.

```bash
docker compose ps
docker compose logs -f api
docker compose down
```

O volume preserva o banco. Para reiniciar os dados de demonstração desde o zero, **somente se puder perder os dados locais**, execute `docker compose down -v` antes de subir novamente.

### Contas iniciais

| Perfil | E-mail | Senha de demonstração |
|---|---|---|
| ADMIN | admin@ifrn.edu.br | Admin@123 |
| SOLICITANTE | solicitante@ifrn.edu.br | Solicitante@123 |
| TECNICO (COTIC) | tecnico.cotic@ifrn.edu.br | Tecnico@123 |
| TECNICO (Manutenção) | tecnico.manut@ifrn.edu.br | Tecnico@123 |

A migration cria também os setores 1 (COTIC) e 2 (Manutenção) e categorias 1 (Equipamentos), 2 (Rede e Internet), 3 (Elétrica), 4 (Infraestrutura).

**Configuração local:** o Compose fornece o ambiente do banco e JWT. Se JWT_SECRET não for fornecida, o entrypoint gera uma chave aleatória antes de iniciar a JVM, permitindo subir sem configuração manual e sem uma chave fixa no código. Nesse modo, reiniciar a API invalida os tokens antigos; para uma chave estável, injete JWT_SECRET (no mínimo 32 bytes aleatórios) pelo ambiente ou arquivo `.env` ignorado pelo Git. Fora do ambiente local, substitua também DB_PASSWORD e as contas de demonstração; configure JWT_EXPIRATION_MS conforme a necessidade.

## Login e requisições

```http
POST /auth/login
Content-Type: application/json

{
  "email": "solicitante@ifrn.edu.br",
  "senha": "Solicitante@123"
}
```

Resposta 200:

```json
{
  "token": "<JWT>",
  "tipo": "Bearer",
  "expiraEmMs": 3600000
}
```

Utilize o token no cabeçalho de cada requisição protegida:

```http
POST /chamados
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "titulo": "Projetor não funciona",
  "descricao": "O equipamento não exibe a imagem",
  "local": "Laboratório 01",
  "categoriaId": 1
}
```

O solicitante é identificado a partir do usuário autenticado. O chamado nasce ABERTO, com a data do servidor e prioridade MEDIA quando omitida.

## Endpoints

| Método e rota | Perfil/escopo | Sucesso |
|---|---|---|
| POST /auth/registrar | Público; cria SOLICITANTE | 201 |
| POST /auth/login | Público | 200 |
| POST /setores | ADMIN | 201 |
| GET /setores | Autenticado | 200 |
| GET /setores/{id} | Autenticado | 200 |
| PUT /setores/{id} | ADMIN | 200 |
| DELETE /setores/{id} | ADMIN | 204 |
| GET /setores/{id}/categorias | Autenticado | 200 |
| POST /categorias | ADMIN | 201 |
| GET /categorias | Autenticado | 200 |
| GET /categorias/{id} | Autenticado | 200 |
| PUT /categorias/{id} | ADMIN | 200 |
| DELETE /categorias/{id} | ADMIN | 204 |
| POST /usuarios | ADMIN; cadastra TECNICO | 201 |
| GET /usuarios | ADMIN | 200 |
| GET /usuarios/{id} | ADMIN | 200 |
| PUT /usuarios/{id} | ADMIN; edita técnico parcialmente | 200 |
| PATCH /usuarios/{id}/desativar | ADMIN; desativa técnico | 200 |
| POST /chamados | SOLICITANTE | 201 |
| GET /chamados | ADMIN todos; SOLICITANTE próprios; TECNICO seu setor | 200 |
| GET /chamados/{id} | Mesmo escopo da listagem; inclui histórico | 200 |
| GET /usuarios/{id}/chamados | ADMIN ou próprio usuário, respeitando escopo | 200 |
| PATCH /chamados/{id}/assumir | TECNICO do setor, chamado ABERTO | 200 |
| PATCH /chamados/{id}/resolver | TECNICO atribuído, EM_ATENDIMENTO; solução obrigatória | 200 |
| PATCH /chamados/{id}/cancelar | SOLICITANTE dono, ABERTO | 200 |
| POST /chamados/{id}/interacoes | SOLICITANTE dono ou TECNICO atribuído; chamado não encerrado | 201 |

A leitura de setores e categorias é permitida aos usuários autenticados para que escolham a categoria. Apenas ADMIN administra esses cadastros. O cancelamento foi mantido da v1, já que a v2 mantém os requisitos anteriores; violações de autorização retornam 403 na v2 (inclusive outro setor), enquanto transições inválidas retornam 409. Desativar um técnico preserva o histórico e impede novos logins e uso dos tokens existentes; há uma proteção contra desativação/mudança de setor com chamado em andamento.

### Paginação e filtros

Todas as coleções de listagem recebem `page` (começa em 0), `size` (padrão 10, máximo 50) e `sort` (por exemplo `dataAbertura,desc`). Retornam `content`, `page`, `size`, `totalElements` e `totalPages`.

| Rota | Filtros |
|---|---|
| /setores | nome |
| /categorias | nome, setorId |
| /setores/{id}/categorias | nome |
| /usuarios | nome, tipo, setorId |
| /chamados | status, prioridade, setorId, categoriaId, solicitanteId, tecnicoId, dataInicio, dataFim |
| /usuarios/{id}/chamados | status |

Datas são no formato AAAA-MM-DD e o dia final está incluído. Os filtros combinam com AND; sem filtro, a restrição do perfil continua aplicada.

Exemplo: `GET /chamados?status=ABERTO&setorId=1&prioridade=ALTA&page=0&size=10&sort=dataAbertura,desc`.

### Erros

400: entrada inválida; 401: credenciais inválidas ou token ausente/inválido; 403: autenticado sem autorização; 404: registro não encontrado; 409: conflito de negócio ou integridade.

```json
{
  "timestamp": "2026-12-16T15:00:00Z",
  "status": 403,
  "mensagem": "Chamado pertence a outro setor",
  "caminho": "/chamados/1/assumir"
}
```

## Migrations e Flyway

As migrations estão em `src/main/resources/db/migration`. V1 cria tabelas, chaves e índices; V2 insere duas áreas, quatro categorias e quatro contas com hashes BCrypt. Ao iniciar, Flyway aplica as migrations pendentes em ordem. A tabela `flyway_schema_history` guarda versões, descrições, datas de execução, resultados e checksums. Se o conteúdo de uma migration já aplicada mudar, o checksum deixa de corresponder e a validação falha. O procedimento correto é manter a migration aplicada e acrescentar V3, V4 etc. para evoluir o banco. O Hibernate usa `ddl-auto=validate`: confere o mapeamento, mas não altera o esquema; `update` dificultaria controlar e reproduzir as alterações em produção.

Documentação: [Flyway Schema History](https://documentation.red-gate.com/flyway/flyway-concepts/migrations/flyway-schema-history-table), [Validate](https://documentation.red-gate.com/flyway/reference/commands/validate).

## Arquitetura e segurança

- `controller`: recebe JSON/parametros, usa Bean Validation, identifica o usuário autenticado e chama service.
- `service`: regras, transações, autorização por dono/setor, chamada ao mapper/repository.
- `repository`: Spring Data JPA; consultas com filtros, EntityGraph para associações nas listas e bloqueio de linha na alteração de chamado.
- `model`: entidades e enums; `@ManyToOne` com LAZY; `@OneToMany` no lado inverso.
- `dto` e `mapper`: contratos da API; MapStruct gera as implementações em `target/generated-sources/annotations`. Nenhuma resposta contém a senha.
- `security`: BCrypt, login, JWT, filtro e regras por URL; `@PreAuthorize` em métodos de serviço.
- `exception`: erros JSON padronizados; erros lançados antes de alcançar o controller são tratados na cadeia de segurança.

## Mostrar o código gerado do MapStruct

Compile o projeto com `./mvnw.cmd clean compile` no Windows. Os cinco mappers gerados pelo MapStruct ficam em `target/generated-sources/annotations`.

Se você tiver apenas Docker, pode extrair o código gerado no estágio de build:

```bash
docker build --target build -t chamados-build .
docker create --name chamados-mappers chamados-build
docker cp chamados-mappers:/app/target/generated-sources/annotations ./mappers-gerados
docker rm chamados-mappers
```

## Testes e demonstração

```bash
./mvnw.cmd clean test
```

Os testes unitários verificam regras de chamado e assinatura do JWT; eles não substituem testes de integração com PostgreSQL e Docker. Depois de subir o Compose, execute a pasta **01 — Demonstração obrigatória** da coleção Postman. Ela registra um novo solicitante, salva tokens, abre chamado, testa 403, assume, interage, resolve, consulta histórico e testa 401. As demais pastas cobrem validação, filtros, cancelamento e cadastros.

Se o botão Send for utilizado manualmente, execute na ordem; o Postman salva automaticamente as variáveis da coleção. No Insomnia, caso os scripts não sejam importados, copie o token e o ID retornado para as respectivas requisições.

Opcionalmente, com a API rodando e Python 3 instalado, execute `python scripts/smoke.py` para verificar 47 respostas HTTP. O projeto precisa ser validado localmente com o Compose na configuração Spring Boot 4.2.0.

## Entrega no GitHub

Registre os commits localmente por etapa de implementação. Crie um repositório público vazio na sua conta, sem README automático. Depois, na pasta do projeto:

```bash
git status
git log --oneline
git remote add origin https://github.com/SEU-USUARIO/sistema-chamados.git
git push -u origin main
```

Antes de enviar o link no Google Sala de Aula, rode e teste o projeto **na própria máquina**, revise o código e faça seus commits de ajustes reais. Confirme que o último commit da branch main contém a versão validada.
