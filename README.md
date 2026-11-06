# CultivaSerra

O CultivaSerra é uma solução web de apoio à decisão agrícola para pequenos e médios produtores da região serrana do Espírito Santo. A base inicial permite autenticação com JWT, cadastro de propriedades, talhões, análises de solo, catálogo de culturas e geração inicial de cenários de recomendação de rotação.

## Estrutura

```text
cultivaserraproject/
├── cultivaserraapi/
├── cultivaserraapp/
├── docker-compose.yml
├── .env.example
└── README.md
```

## Tecnologias

- Backend: Java 21, Spring Boot, Spring Security, Spring Data JPA, Flyway, PostgreSQL, Swagger/OpenAPI
- Frontend: React, TypeScript, Vite, React Router, Axios, React Hook Form, Zod, Tailwind CSS
- Infraestrutura: Docker Compose, PostgreSQL 16, Node 20, Eclipse Temurin 21

## Como subir com Docker Compose

1. Entre na pasta `cultivaserra`.
2. Ajuste as variáveis com base no arquivo `.env.example`, se necessário.
3. Execute:

```bash
docker compose up --build
```

## Como rodar o backend localmente

1. Suba um PostgreSQL local ou via Docker com o banco `cultivaserradb`.
2. Entre em `cultivaserraapi`.
3. Execute:

```bash
mvn spring-boot:run
```

## Como rodar o frontend localmente

1. Entre em `cultivaserraapp`.
2. Instale as dependências:

```bash
npm install
```

3. Inicie o Vite:

```bash
npm run dev
```

## Banco de dados e credenciais iniciais

- Banco padrão: `cultivaserradb`
- Usuário administrador inicial:
  - E-mail: `admin@cultivaserra.com`
  - Senha: `admin123`

## URLs principais

- Backend: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui/index.html
- Swagger alias: http://localhost:8080/swagger-ui.html
- OpenAPI: http://localhost:8080/v3/api-docs
- Frontend: http://localhost:5173
- PostgreSQL: localhost:5432

## Observações

- O backend usa Flyway para criar as tabelas e inserir dados iniciais.
- O frontend envia JWT automaticamente no header `Authorization: Bearer TOKEN`.
- Em caso de `401`, a sessão local é limpa e o usuário é redirecionado para o login.
