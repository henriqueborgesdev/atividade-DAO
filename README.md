# Sistema Locadora — Parte 2 (JPA/Hibernate + DAO + MySQL)

## Como rodar

1. Tenha o MySQL rodando em `localhost:3306` com usuário `root` e senha `123456`
   (para mudar, edite `src/main/resources/META-INF/persistence.xml`).
2. Rode:

   ```bash
   mvn compile exec:java
   ```

   Ou abra o `Main.java` no VS Code/IntelliJ e clique em **Run** (o Maven baixa o Hibernate e o driver sozinho).

O banco `bd_locadora` e as tabelas são criados automaticamente pelo Hibernate.

Ao rodar, aparece um **menu no console** para cadastrar clientes, veículos e acessórios,
alugar, devolver e listar. Tudo fica salvo no MySQL (dá para conferir no DBeaver) e
continua lá na próxima execução. Na primeira execução é criado um administrador padrão,
que fica registrado como responsável pelos aluguéis.

## Estrutura

```
src/main/java/
├── Main.java            menu no console (cadastrar, alugar, devolver, listar)
├── Locadora.java        regras de negócio (alugar, devolver...)
├── model/               entidades (classes com anotações JPA)
└── dao/                 acesso ao banco
    ├── JPAUtil.java     cria o EntityManagerFactory (substitui o antigo ConexaoBD)
    ├── DAO.java         CRUD genérico: salvar, buscarPorId, listarTodos, atualizar, remover
    └── ClienteDAO, VeiculoDAO, AluguelDAO, AdministradorDAO, AcessorioDAO
src/main/resources/META-INF/persistence.xml   configuração da conexão
```

## Diagrama das entidades

```
Cliente 1 ──────── N Aluguel N ──────── N Acessorio
 (@Embedded Endereco)  │   (tabela aluguel_acessorio)
                       ├── N:1 Veiculo  (Carro | Moto | Caminhonete)
                       └── N:1 Administrador (@Embedded Endereco)
```

## Onde está cada requisito do professor

| Requisito | Onde | Explicação |
|---|---|---|
| **@OneToMany / @ManyToOne bidirecional com mappedBy** | `Cliente.alugueis` e `Aluguel.cliente` | Um cliente tem vários aluguéis. O `mappedBy = "cliente"` fica no lado "Um" (Cliente) e diz que a chave estrangeira `cliente_id` é controlada pelo lado "Muitos" (Aluguel). |
| **@ManyToMany com @JoinTable** | `Aluguel.acessorios` | Um aluguel tem vários acessórios (GPS, cadeirinha) e um acessório aparece em vários aluguéis. O `@JoinTable` cria a tabela `aluguel_acessorio` sem precisar de uma classe para ela. |
| **@Embedded / @Embeddable** | `Endereco` (embutido em `Pessoa`) | Endereço é um objeto de valor: não tem ID nem tabela. As colunas `rua`, `numero`, `cidade` e `estado` ficam dentro das tabelas `cliente` e `administrador`. |
| **Enum com @Enumerated(EnumType.STRING)** | `Aluguel.status` (`StatusAluguel`) | Grava `"ATIVO"` / `"FINALIZADO"` como texto no banco, e não 0/1. |
| **Cascata (CascadeType.ALL)** | `Cliente.alugueis` + `Locadora.alugarVeiculo` | Ao alugar, o aluguel é adicionado à lista do cliente e só o **cliente** é salvo. O aluguel vai para o banco em cascata. |

### Extras
- **Herança no banco:** `Veiculo` usa `@Inheritance(SINGLE_TABLE)`. Carro, Moto e Caminhonete ficam na tabela `veiculo`, e a coluna `tipo` diz qual é qual.
- **Pessoa** é `@MappedSuperclass`: não vira tabela, só passa os atributos para Cliente e Administrador.
- **Consultas JPQL:** `VeiculoDAO.listarDisponiveis()` e `AluguelDAO.listarPorStatus()`.
- **Transações:** todo `salvar`/`atualizar`/`remover` roda dentro de `begin()` / `commit()`, com `rollback()` em caso de erro (`DAO.executarEmTransacao`).

## O que mudou em relação à versão JDBC
- Não escrevemos mais SQL: o Hibernate gera os `INSERT`/`SELECT`/`UPDATE`/`DELETE` a partir das anotações. Para vê-los, coloque `hibernate.show_sql = true` no `persistence.xml`.
- Os IDs não são mais passados no construtor: o banco gera e o Hibernate preenche sozinho.
- O `boolean finalizado` do aluguel virou o enum `StatusAluguel`.
- Entrou a entidade nova `Acessorio`, para atender ao requisito de N:N.
