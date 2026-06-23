# Syscam - API de Videomonitoramento

Projeto final da disciplina de Backend, desenvolvido como uma API REST para gestão de dispositivos de segurança e monitoramento. O sistema foi estruturado para atender aos requisitos de CRUD, tratamento de exceções e persistência de dados.
Esse projeto foi feito para conjunto com a diciplina de desenvolvimento em web, por isso irei criar um outro repositório com apenas minha parte do backend, mas deixarei o link do git completo aqui.
https://github.com/NaiiiLr/SysCam.git


## Tecnologias Utilizadas

- Java 17+
- Spring Boot 3 (Spring Web, Spring Data JPA, Spring Security)
- Banco de Dados: PostgreSQL
- Segurança: Autenticação via JWT (JSON Web Tokens)
- Gerenciador de Dependências: Maven

## Critérios de Avaliação Atendidos

O projeto contempla os requisitos técnicos solicitados:
- API REST com utilização correta de verbos HTTP (GET, POST, PUT, DELETE).
- Estrutura de camadas (Controller, Service, Repository, Model, DTO, Exception).
- Tratamento de exceções com ControllerAdvice retornando status HTTP adequados (400, 404, 500).
- Recursos de paginação, ordenação e filtros para listagens.
- Aplicação de conceitos de POO (Herança, Polimorfismo, Encapsulamento).

## Configuração do Ambiente

1. Certifique-se de ter o PostgreSQL rodando.
2. Configure o arquivo `src/main/resources/application.properties` com suas credenciais:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/syscam?currentSchema=public
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha
spring.jpa.hibernate.ddl-auto=update
syscam.jwt.secret=U3lzY2FtU3VwZXJTZWNyZXRLZXkyMDI2UHJvZHVjYW8=

```

3. Para executar o projeto, utilize o comando:
./mvnw spring-boot:run

## Endpoints Principais

Link para o postman
https://renanzaninity-5404711.postman.co/workspace/Default-workspace~7f74987d-2d5c-44e1-94de-2cc434a723d6/environment/54544507-e39143a5-0f98-4c3c-8d20-f2de8c196a75?action=share&creator=54544507

### Autenticação

* POST /api/auth/login: Realiza o login e retorna o token JWT.
* Você vai precisar do token JWT para realizar os próximos passos! Salve ele e não esqueça de colocar ele no Authorization com o type Bearer Token!
### Gestão de Usuários

* POST /api/users: Cria um novo usuário.
* GET /api/users: Lista todos os usuários.
* GET /api/users/{id}: Busca usuário por ID.
* PUT /api/users/{id}: Atualiza dados do usuário.
* DELETE /api/users/{id}: Remove o usuário (Soft Delete).

### Câmeras

* GET /api/cameras: Lista câmeras com suporte a paginação e ordenação (Ex: /api/cameras?page=0&size=5&sort=name,asc).

### Vídeos

* GET /api/videos/camera/{cameraId}: Lista gravações de uma câmera específica.
* GET /api/videos/stream/{id}: Realiza o streaming do arquivo de vídeo.

## Autores

Renan Matias Zanini
