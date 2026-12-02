# API de Livros — Spring Boot + Spring Data JPA

API REST com CRUD da tabela `livros` (MySQL).

## Tecnologias
- Java 21
- Spring Boot 4.2 (Spring Web MVC, Spring Data JPA, Validation)
- MySQL (driver `mysql-connector-j`)
- H2 em memória (somente nos testes automatizados)

## Estrutura
```
src/main/java/br/edu/unifasipe/livros/
├── ApiLivrosApplication.java        # classe principal
├── model/Livro.java                 # entidade mapeada para a tabela `livros`
├── repository/LivroRepository.java  # JpaRepository<Livro, Long>
└── controller/LivroController.java  # rotas /livros
database/livros.sql                  # script de criação do banco/tabela
```

## Como executar
1. Inicie o MySQL na porta 3306.
2. (Opcional) Rode `database/livros.sql`. Se não rodar, o banco `livraria` e a tabela `livros`
   são criados automaticamente na primeira execução.
3. Ajuste usuário/senha em `src/main/resources/application.properties`
   (padrão: `root` / `root`) ou use as variáveis `DB_USERNAME` e `DB_PASSWORD`.
4. Execute:
   - Linux/macOS: `./mvnw spring-boot:run`
   - Windows: `mvnw.cmd spring-boot:run`

A API sobe em `http://localhost:8080`.

## Rotas

| Método | Rota           | Descrição                         | Respostas          |
|--------|----------------|-----------------------------------|--------------------|
| POST   | `/livros`      | Salvar um novo livro              | 201, 400           |
| GET    | `/livros`      | Listar todos os livros            | 200                |
| GET    | `/livros/{id}` | Buscar um livro por ID            | 200, 404           |
| PUT    | `/livros/{id}` | Atualizar um livro existente      | 200, 400, 404      |
| DELETE | `/livros/{id}` | Excluir um livro                  | 204, 404           |

Corpo da requisição (POST e PUT):
```json
{
  "titulo": "Nome do Livro",
  "autor": "Autor do Livro",
  "codigoIsbn": "123456",
  "preco": 54.99,
  "anoPublicacao": "2025-01-01"
}
```

## Exemplos com curl
```bash
curl -X POST http://localhost:8080/livros -H "Content-Type: application/json" \
  -d '{"titulo":"Nome do Livro","autor":"Autor do Livro","codigoIsbn":"123456","preco":54.99,"anoPublicacao":"2025-01-01"}'
curl http://localhost:8080/livros
curl http://localhost:8080/livros/1
curl -X PUT http://localhost:8080/livros/1 -H "Content-Type: application/json" \
  -d '{"titulo":"Novo Título","autor":"Autor do Livro","codigoIsbn":"123456","preco":60.00,"anoPublicacao":"2025-01-01"}'
curl -X DELETE http://localhost:8080/livros/1
```

## Testes
`./mvnw test` executa o CRUD completo contra um banco H2 em memória (não precisa do MySQL).
