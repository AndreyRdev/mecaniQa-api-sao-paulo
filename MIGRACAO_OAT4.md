# OAT 4 — Migração para Spring Data JPA + Injeção de Dependências + @RestControllerAdvice

## ⚠️ Ponto de partida

O `.zip` recebido estava com os arquivos apagados da pasta de trabalho (o Git os guardava) e, ao restaurá-los do histórico, o código era o da **OAT 2**: repositórios **em memória** com `getInstance()`, sem JDBC, sem MySQL, sem camada `Service` e sem exceções customizadas. O enunciado parte do projeto da **OAT 3**, que não está no repositório.

Por isso esta entrega foi feita **direto do estado OAT 2 para o estado final pedido na OAT 4**, criando as peças que a OAT 3 teria deixado prontas (Services, exceções). Se você tiver o projeto real da OAT 3, vale reaplicar o mesmo plano sobre ele (ver "Se você tiver o projeto da OAT 3").

## Plano executado

1. `build.gradle.kts`: `spring-boot-starter-data-jpa`, `mysql-connector-j` (runtime) e H2 só para teste.
2. `application.properties`: datasource MySQL (via `DB_URL`/`DB_USER`/`DB_PASSWORD`), `ddl-auto=update`, `show-sql`, `format_sql`, `open-in-view=false`.
3. Entidades JPA (`@Entity`, `@Table`, `@Id`, `@GeneratedValue(IDENTITY)`, `@Column`, relacionamentos). Os contadores estáticos (`contador++`) foram removidos: o id agora é do banco.
4. Repositórios: interfaces `@Repository extends JpaRepository<Entidade, Long>` com *derived queries* (`existsByCpfCnpj`, `findByStatus`, `findByCliente_IdCliente`...).
5. Mappers viraram `@Component` **sem acesso a repositórios** (o Service resolve as entidades e passa prontas).
6. Camada `service/` nova, `@Service` + `@Transactional` (readOnly na classe, escrita nos métodos que alteram).
7. Controllers: só injeção por construtor, só Services, sem `try/catch`.
8. `exception/`: `ResourceNotFoundException` (404), `InvalidRequestException` (400), `BusinessRuleException` (409) e `GlobalExceptionHandler` (`@RestControllerAdvice`) com payload único `ApiError`.

## Mapeamento ORM

| Entidade | Tabela | Relacionamentos |
|---|---|---|
| Cliente | `clientes` | 1—N Veículo, 1—N OrdemServico (lado inverso, `mappedBy`) |
| Veiculo | `veiculos` | N—1 Cliente (`id_cliente`), 1—N OrdemServico |
| OrdemServico | `ordens_servico` | N—1 Cliente, N—1 Veiculo, **N—N Servicos** (`ordem_servico_servicos`), 1—N PedidoPecas (cascade ALL + orphanRemoval) |
| Servicos | `servicos` | — |
| Pecas | `pecas` | — |
| PedidoPecas | `pedidos_pecas` | N—1 OrdemServico (`numero_os`), 1—N ItemPedido (cascade ALL + orphanRemoval) |
| ItemPedido | `itens_pedido` | N—1 PedidoPecas, N—1 Pecas |

Todos os `@ManyToOne` são `LAZY`; enums gravados como `STRING`; `cpf_cnpj` e `placa` são `UNIQUE`.

## O que mudou de contrato (leia antes de testar)

- **Novos endpoints** `/api/clientes` e `/api/veiculos` (CRUD). Na OAT 2 existiam DTOs e Mappers para eles, mas nenhum controller, então era impossível criar uma OS pela API.
- `/api/pecas` e `/api/servicos` agora usam **DTOs** (antes recebiam/devolviam a entidade). Nomes de campos de Peça foram preservados. Em Serviço, o DTO usava `descricao`; passou a `nomeServico` (igual ao JSON antigo da entidade e ao Postman da OAT 1).
- `PUT /api/pecas/{id}` e `PUT /api/servicos/{id}` agora devolvem o recurso atualizado (antes: 200 sem corpo). `PUT` de serviço também atualiza o nome (antes ignorava).
- `POST /api/servicos/cadastar` (typo da OAT 2) foi mantido; `/cadastrar` também funciona.
- `POST /api/pedidoPecas/{n}/itens`: o pedido vem **da URL**. Antes o Mapper buscava o pedido pelo `numeroPedido` do corpo (bug: sem ele, 400).
- `OrdemServicoDTO.idsServicos` agora é aceito na criação e devolvido; `idsPedidosPecas` e `idsItens` passam a vir preenchidos.
- Erros: todos com corpo JSON `{timestamp, status, error, message, path}` (antes: corpo vazio).
- Controllers renomeados: `pecasController` → `PecasController`, `servicosContoller` → `ServicosController`.

## Revisão crítica — riscos tratados e pendências

| Risco | Como foi tratado |
|---|---|
| `LazyInitializationException` | `open-in-view=false`; o DTO é montado **dentro** do Service (`@Transactional`). Entidade nunca é serializada. |
| `toString()` acessando coleções/relacionamentos LAZY | Removidos de Cliente, OrdemServico, PedidoPecas, ItemPedido. |
| `orphanRemoval` + `setItens()/setPedidosPecas()` trocando a lista | Setters agora fazem `clear()+addAll()` na mesma instância. |
| FK ao apagar (cliente com veículo, serviço em OS) | `delete` + `flush()` no Service → `DataIntegrityViolationException` → **409**. |
| Rotas/métodos inexistentes virando 500 | Handler estende `ResponseEntityExceptionHandler` (mantém 404/405/400 do Spring). |
| N+1 em listagens (`quantidadeVeiculos`, `idsItens`) | Aceito na OAT; solução futura: `@EntityGraph`/`JOIN FETCH` ou contagem por query. |
| `double` para dinheiro | Mantido do código original; o correto seria `BigDecimal` + `DECIMAL(10,2)`. |
| `ddl-auto=update` | Ok para a OAT; em produção usar Flyway/Liquibase + `validate`. |
| OS com veículo de outro cliente | Não validado (não era regra original). Candidato a regra de negócio → 409. |

## Executando

```bash
# MySQL rodando em localhost:3306 (o banco 'mecaniqa' é criado automaticamente)
export DB_USER=root DB_PASSWORD=sua_senha     # opcional: DB_URL
./gradlew bootRun
bash src/docs/testes-curl.sh                  # roteiro completo (feliz + erros + limpeza)
./gradlew test                                # usa H2 em memória, não precisa de MySQL
```

## Arquivos antigos removidos / substituídos

Nesta base **não havia** JDBC, `ResultSet` Mappers nem a interface `Repository<T, ID>`, então não há o que apagar. O que foi **substituído**: as 7 classes `*Repository` com `getInstance()` (agora interfaces JPA) e os 4 controllers com `try/catch`.

## Se você tiver o projeto da OAT 3

Reaplique os mesmos passos sobre ele. As partes diretamente reaproveitáveis daqui: `GlobalExceptionHandler` (troque as 3 exceções pelas suas), as anotações das entidades (confira nomes de tabela/coluna contra seu DDL da OAT 3 e ajuste `@Table/@Column`) e as interfaces `JpaRepository`. Se o banco da OAT 3 já existe com dados, use `ddl-auto=validate` na primeira execução para descobrir divergências sem alterar o schema.
