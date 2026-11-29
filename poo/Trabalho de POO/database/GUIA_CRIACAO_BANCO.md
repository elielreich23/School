# Guia para criar o banco de dados da escola

Este guia prepara o PostgreSQL para o projeto Java. O nome do banco será `escola_idiomas`, e o arquivo com as tabelas é `database/schema.sql`.

## 1. Instalar e iniciar o PostgreSQL

1. Instale o PostgreSQL para Windows e mantenha o pgAdmin selecionado no instalador.
2. Durante a instalação, anote a senha definida para o usuário administrador `postgres` e a porta escolhida. A porta padrão usada pelo projeto é `5432`.
3. Abra o **pgAdmin 4** pelo menu Iniciar.
4. Se solicitado, informe a senha mestra do pgAdmin. Essa senha desbloqueia as senhas que o pgAdmin guarda; ela não é necessariamente a senha do banco.
5. No painel **Browser**, expanda **Servers** e selecione o servidor local. Se o servidor não estiver registrado, clique com o botão direito em **Servers > Register > Server**:
   - Aba **General**: dê o nome `PostgreSQL local`.
   - Aba **Connection**: em **Host name/address**, use `localhost`; em **Port**, use `5432` (ou a porta escolhida); em **Maintenance database**, use `postgres`; em **Username**, use `postgres`; informe a senha definida na instalação.
   - Clique **Save**.

O comando `CREATE DATABASE` requer um usuário administrador ou um usuário que tenha permissão `CREATEDB`.[Documentação PostgreSQL](https://www.postgresql.org/docs/current/sql-createdatabase.html)

## 2. Criar o banco vazio

1. No pgAdmin, expanda o servidor local.
2. Clique com o botão direito em **Databases** e selecione **Create > Database...**.
3. Em **Database**, escreva `escola_idiomas`.
4. Em **Owner**, escolha `postgres` (ou o usuário que será dono do banco).
5. Clique **Save**.
6. Clique com o botão direito em **Databases** e escolha **Refresh**. Confirme que `escola_idiomas` aparece na lista.

Também é possível criar o banco pelo Query Tool conectado ao banco administrativo `postgres`. Execute:

```sql
CREATE DATABASE escola_idiomas;
```

Não execute esse comando conectado ao banco `escola_idiomas` que ainda não existe. Se o banco já existir, não é necessário criá-lo novamente.

## 3. Criar as tabelas e relacionamentos do projeto

1. No painel **Browser**, clique em `escola_idiomas` para selecioná-lo.
2. Abra o **Query Tool** pelo menu **Tools > Query Tool** ou pelo menu de contexto do banco selecionado.
3. No editor SQL, use o botão **Open File** e selecione `database/schema.sql` dentro da pasta do projeto.
4. Confirme que o Query Tool está conectado ao banco `escola_idiomas` (a conexão atual aparece no próprio Query Tool).
5. Clique em **Execute script** (ícone de execução) ou pressione **F5**. O Query Tool executa o conteúdo do editor e apresenta o resultado na aba **Messages**.[Documentação do Query Tool](https://www.pgadmin.org/docs/pgadmin4/latest/query_tool.html)
6. Se houver erro, leia a mensagem, corrija o problema e execute o script novamente. O esquema usa `CREATE TABLE IF NOT EXISTS`, então executar novamente não duplica as tabelas existentes.

O script cria tabelas para alunos, professores, cursos e módulos, turmas, matrículas e mensalidades, pagamentos, avaliações e notas, frequência, materiais e vendas, aulas particulares, certificados e configurações. Também cria chaves primárias, chaves estrangeiras e regras de validação.

## 4. Conferir se a estrutura foi criada

No Query Tool conectado ao banco `escola_idiomas`, execute:

```sql
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;
```

Devem aparecer, entre outras, as tabelas `aluno`, `professor`, `curso`, `modulo`, `turma`, `matricula`, `mensalidade`, `pagamento`, `avaliacao`, `nota`, `registro_frequencia`, `material`, `venda` e `configuracao`.

Confira também a configuração inicial:

```sql
SELECT * FROM configuracao;
```

O resultado esperado é uma linha com `id = 1`, multa `0.02`, juros mensal `0.01`, nota mínima `7.00` e frequência mínima `0.75`.

## 5. Definir usuário e senha para a aplicação

Para um trabalho local, é possível usar `postgres` para a aplicação. Em um ambiente compartilhado, prefira um usuário próprio com permissões limitadas ao banco do projeto.

No pgAdmin, clique com o botão direito em **Login/Group Roles > Create > Login/Group Role...**. Dê um nome ao usuário, por exemplo `escola_app`; na aba **Definition**, defina a senha. Depois, na aba **Privileges**, permita **Can login?**. Para conceder acesso ao banco, execute no Query Tool conectado como administrador:

```sql
GRANT CONNECT ON DATABASE escola_idiomas TO escola_app;
GRANT USAGE, CREATE ON SCHEMA public TO escola_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO escola_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO escola_app;
```

Se as tabelas já tiverem sido criadas, esses comandos concedem os privilégios necessários a elas e às sequências de identidade.

## 6. Configurar as variáveis JDBC no Windows

Abra o PowerShell que será usado para iniciar o programa e defina as variáveis para aquela sessão (troque o usuário e a senha pelos valores escolhidos):

```powershell
$env:ESCOLA_DB_URL = "jdbc:postgresql://localhost:5432/escola_idiomas"
$env:ESCOLA_DB_USER = "escola_app"
$env:ESCOLA_DB_PASSWORD = "sua_senha"
```

Se escolheu outra porta, altere `5432` na URL. Essas variáveis são lidas por `persistencia/ConexaoFactory.java`. Não coloque a senha diretamente no código nem faça commit de arquivos com credenciais.

Para executar pelo Eclipse, configure as mesmas variáveis na configuração de execução: **Run > Run Configurations... > Java Application > (sua aplicação) > Environment**. Defina `ESCOLA_DB_URL`, `ESCOLA_DB_USER` e `ESCOLA_DB_PASSWORD` e aplique as alterações.

## 7. Importar e testar pelo Eclipse

### Importar o projeto como Maven

1. Abra o Eclipse e selecione um workspace.
2. Acesse **File > Import... > Maven > Existing Maven Projects > Next**.
3. Em **Root Directory**, selecione a pasta que contém `pom.xml`.
4. Aguarde o Eclipse localizar o projeto e marque-o na lista.
5. Clique em **Finish**. Aguarde o download do driver JDBC e das ferramentas Maven. Se aparecer erro de dependência, clique com o botão direito no projeto e use **Maven > Update Project...**; marque **Force Update of Snapshots/Releases** e confirme.

Se o projeto já estiver no workspace, confira se aparece **Maven Dependencies** na árvore do projeto. Caso não apareça, clique com o botão direito no projeto e selecione **Configure > Convert to Maven Project**; depois execute **Maven > Update Project...**.

### Configurar a execução da GUI

1. No **Package Explorer**, abra `apresentacao > InterfaceGrafica.java`.
2. Clique com o botão direito no arquivo e escolha **Run As > Java Application**. Se o Eclipse pedir para salvar uma configuração, confirme.
3. Abra **Run > Run Configurations... > Java Application** e selecione a configuração `InterfaceGrafica`.
4. Abra a aba **Environment** e clique em **New...** para cadastrar as seguintes variáveis. Use o usuário e a senha reais configurados no PostgreSQL:

   | Name | Value |
   |---|---|
   | `ESCOLA_DB_URL` | `jdbc:postgresql://localhost:5432/escola_idiomas` |
   | `ESCOLA_DB_USER` | `escola_app` ou `postgres` |
   | `ESCOLA_DB_PASSWORD` | senha desse usuário |

5. Se o PostgreSQL usa outra porta, troque `5432` na URL. Clique em **Apply** e depois em **Run**.

### Confirmar a conexão e a persistência

1. Se a conexão funcionar, a janela abrirá e a barra inferior mostrará **“PostgreSQL conectado; dados carregados.”**
2. Na interface, cadastre um aluno ou um curso usando um identificador de teste que ainda não exista. Cadastros de professor também podem ser verificados.
3. No pgAdmin, abra o Query Tool conectado a `escola_idiomas` e consulte os dados:

   ```sql
   SELECT cpf, nome FROM aluno ORDER BY nome;
   SELECT cpf, nome FROM professor ORDER BY nome;
   SELECT codigo, idioma FROM curso ORDER BY codigo;
   ```

4. Feche e inicie novamente a aplicação pelo Eclipse. Os alunos, professores e cursos salvos devem reaparecer nas respectivas telas.

Se a janela mostrar **“Falha ao conectar ao banco”**, confira nesta ordem: serviço PostgreSQL iniciado; nome do banco e porta; schema criado; dependência **Maven Dependencies** carregada; e nomes/valores das três variáveis de ambiente. A configuração de execução do Eclipse tem seu próprio ambiente: variáveis definidas em outra janela do PowerShell não são automaticamente copiadas para ela.

### O que este teste cobre

A GUI está conectada com `Sistema(true)`. Nesta implementação, o banco carrega e grava alunos, professores e cursos/módulos (incluindo interesses, qualificações e pré-requisitos). As demais áreas da GUI ainda não foram ligadas aos DAOs, então os cadastros de turmas, matrículas, mensalidades, pagamentos, avaliações, frequência, aulas particulares, certificados, materiais e vendas ainda não devem ser considerados persistentes.

## Alternativa pelo terminal (psql)

Em um PowerShell com `psql` no `PATH`, crie o banco e execute o esquema:

```powershell
createdb -h localhost -p 5432 -U postgres escola_idiomas
psql -h localhost -p 5432 -U postgres -d escola_idiomas -f "C:\caminho\para\Trabalho de POO\database\schema.sql"
```

O `psql` aceita `-f` para ler e executar comandos de um arquivo SQL.[Documentação do psql](https://www.postgresql.org/docs/current/app-psql.html)

No Windows, se `createdb` ou `psql` não forem reconhecidos, use o caminho completo da pasta `bin` da versão instalada, por exemplo `C:\Program Files\PostgreSQL\14\bin\psql.exe`, ajustando a versão e o caminho para a instalação local.
