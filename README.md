# Loja API

API REST para cadastrar categorias e produtos, filtrar o catálogo e registrar pedidos com baixa de estoque. Projeto em Java 21 com Spring Boot, Spring Data JPA, PostgreSQL 17, Spring Security e Swagger UI.

## Executar no Windows com PowerShell

Tenha Java 21, Maven 3.9 ou superior e Docker com Compose. Abra o PowerShell na pasta que contém o `pom.xml`.

```powershell
docker compose up -d
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Abra [Swagger UI](http://localhost:8080/swagger-ui/index.html). O perfil `demo` atende em loopback e cria as contas abaixo no primeiro uso. As senhas ficam no PostgreSQL protegidas com BCrypt. O token de demonstração expira em uma hora e deve ser emitido novamente se a aplicação reiniciar sem uma chave definida.

| Perfil | E-mail | Senha de demonstração |
| --- | --- | --- |
| ADMIN | `admin@loja.test` | `AdminLoja@123` |
| COMUM | `cliente@loja.test` | `ClienteLoja@123` |

Se já tiver um PostgreSQL instalado, crie um banco vazio e configure `LOJA_DB_URL`, `LOJA_DB_USER` e `LOJA_DB_PASSWORD` antes de iniciar o Maven. Por exemplo, `LOJA_DB_URL` recebe `jdbc:postgresql://localhost:5432/loja`. Se a porta 5432 já estiver ocupada e você preferir o Docker, configure `$env:LOJA_DB_PORT = '5433'` antes de executar os dois comandos.

Para executar sem o perfil `demo`, defina `LOJA_JWT_SECRET` com uma chave aleatória de pelo menos 32 bytes e use `LOJA_ADMIN_SENHA` e `LOJA_COMUM_SENHA` para criar as contas iniciais em um banco vazio. Essas variáveis são usadas no cadastro inicial. Use uma base nova ao sair do perfil de demonstração.

## Operações

| Método e rota | Acesso | Operação |
| --- | --- | --- |
| `POST /auth/login` | Público | Autenticar e obter JWT |
| `POST /categorias` | ADMIN | Criar categoria |
| `GET /categorias`, `GET /categorias/{id}` | ADMIN e COMUM | Listar ou buscar categorias |
| `GET /categorias/{id}/produtos` | ADMIN e COMUM | Listar produtos pelo ID da categoria no caminho |
| `POST /produtos` | ADMIN | Criar produto |
| `GET /produtos` | ADMIN e COMUM | Listar produtos e combinar filtros por nome e cor |
| `GET /produtos/{id}` | ADMIN e COMUM | Buscar produto por ID |
| `PUT /produtos/{id}` | ADMIN | Atualizar o cadastro de um produto |
| `DELETE /produtos/{id}` | ADMIN | Excluir produto |
| `POST /pedidos` | ADMIN e COMUM | Criar pedido e descontar estoque |
| `GET /pedidos` | ADMIN e COMUM | Listar todos os pedidos como ADMIN ou os próprios como COMUM |

## Demonstrar no Swagger

1. Abra `POST /auth/login`, clique em **Try it out** e envie `{"email":"admin@loja.test","senha":"AdminLoja@123"}`. Copie o campo `token` para **Authorize**. O Swagger acrescenta o prefixo Bearer.
2. Cadastre uma categoria com `POST /categorias` e o corpo `{"nome":"Papelaria"}`. Anote o ID retornado. Se esse nome já estiver cadastrado, use o ID disponível em `GET /categorias`.
3. Cadastre um produto com `POST /produtos` e o corpo `{"nome":"Caneta gel","cor":"Azul","preco":6.50,"estoque":20,"categoriaId":1}`. Use o ID da categoria criada e anote o ID do produto na resposta `201`.
4. Rode `GET /produtos` com `nome=caneta` e `cor=azul`. Rode também `GET /categorias/{id}/produtos` usando o ID da categoria.
5. Consulte o produto pelo ID. Em `PUT /produtos/{id}`, envie o mesmo corpo do cadastro com um novo preço, por exemplo `7.50`.
6. Faça login com a conta COMUM. Em **Authorize**, remova a autorização anterior e insira o novo token. Tente excluir o produto e mostre a resposta `403`.
7. Crie um pedido com `POST /pedidos` e `{"itens":[{"produtoId":1,"quantidade":2}]}`. Substitua o ID pelo retorno do cadastro. Consulte novamente o produto para ver o estoque passar de 20 para 18. Confira `GET /pedidos`.
8. Autorize novamente como ADMIN, exclua o produto e mostre a resposta `204`. Uma consulta posterior pelo ID retorna `404`. O pedido já realizado conserva o nome, o preço unitário e a quantidade comprada.

## Código para apresentação

| Onde | O que mostrar |
| --- | --- |
| `controller/ProdutoController.java` | Rotas do CRUD e parâmetros opcionais |
| `service/ProdutoService.java` | Regras de cadastro e validação da categoria |
| `repository/ProdutoRepository.java` | Consultas JPA por categoria, nome e cor |
| `dto/ProdutoDto.java` | `record` de entrada com validação e `record` de saída |
| `model/Categoria.java` e `model/Produto.java` | Relação 1:N, persistida pela chave estrangeira `categoria_id` |
| `config/SegurancaConfig.java` | Proteção das rotas e permissões ADMIN/COMUM |
| `service/PedidoService.java` | Transação de pedido, cálculo do total e baixa de estoque |

Os filtros de nome e cor aceitam trechos de texto, ignoram maiúsculas e minúsculas e são combinados com AND. Um pedido com estoque insuficiente retorna `409` e a transação é revertida. Os dados permanecem no volume do PostgreSQL ao reiniciar a aplicação.
