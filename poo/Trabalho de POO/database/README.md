# PostgreSQL e JDBC

Para instalar o PostgreSQL, criar o banco, executar o esquema e configurar o Eclipse, siga [GUIA_CRIACAO_BANCO.md](GUIA_CRIACAO_BANCO.md).

1. Crie um banco chamado `escola_idiomas` no PostgreSQL.
2. Execute `schema.sql` nesse banco usando pgAdmin ou `psql`.
3. Configure estas variáveis de ambiente no terminal usado para iniciar a aplicação:

```powershell
$env:ESCOLA_DB_URL = "jdbc:postgresql://localhost:5432/escola_idiomas"
$env:ESCOLA_DB_USER = "seu_usuario"
$env:ESCOLA_DB_PASSWORD = "sua_senha"
```

O projeto usa o driver pgJDBC declarado no `pom.xml`. A senha fica fora do código e do repositório. `ConexaoFactory.abrir()` lê as variáveis e abre uma conexão JDBC.

## Primeiro recorte implementado

O pacote `persistencia` contém `ConexaoFactory` e os DAOs `AlunoDAO`, `ProfessorDAO` e `CursoDAO`. `Sistema(true)` carrega alunos, professores e cursos do banco ao iniciar, e as operações de cadastro, alteração e remoção desses dados já são encaminhadas aos DAOs. Interesses dos alunos, qualificações dos professores, módulos e pré-requisitos também são gravados.

O construtor sem argumento (`new Sistema()`) continua usando somente memória para manter o programa de demonstração da Etapa I. A interface gráfica ainda precisa ser conectada ao modo persistente depois que os DAOs das demais funcionalidades forem implementados; matrículas, parcelas, pagamentos, turmas, notas, frequência, aulas, certificados, materiais e vendas ainda não estão sendo salvos nesta fase.

## Abrir no Eclipse

Use **File > Import > Existing Maven Projects**, selecione a pasta do projeto e conclua a importação. O Eclipse baixa a dependência definida no `pom.xml`. Para executar contra PostgreSQL, defina as três variáveis acima na configuração de execução e use `new Sistema(true)` no ponto de inicialização. Antes disso, crie o banco e execute `schema.sql`.
