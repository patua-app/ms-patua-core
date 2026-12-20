# ms-patua-core

Núcleo do backend do Patuá em arquitetura de monólito modular hexagonal (Ports & Adapters), com PostgreSQL, Flyway e Apache Kafka (Transactional Outbox).

## Módulos

- `identity`: contas PF/PJ, preferências, privacidade e status de suspensão.
- `pet`: animais, código único Patuá, linha do tempo, vacinas e consultas declaradas.
- `negotiation`: match, chat de cruzamento, gravidez, despesas e chats de venda.
- `marketplace`: vitrines separadas de venda e adoção, anúncios e transferência de tutor.
- `compliance`: regras territoriais versionadas, validação documental (BrasilAPI, PDFBox, BouncyCastle) e elegibilidade.
- `moderation`: denúncias, sigilo do denunciante, triagem IA revisável e contestação.
- `audit`: logs funcionais/acesso, retenção e `outbox_events`.
- `shared`: correlação (`X-Correlation-Id`), erros padronizados, segurança JWT, OpenAPI e contratos de eventos.

## Execução local

1. Suba a infraestrutura na raiz do workspace (`docker compose up -d`).
2. Copie `.env.example` para `.env` se precisar sobrescrever valores locais.
3. Rode `mvn spring-boot:run`.

Swagger UI: `http://localhost:8080/swagger-ui.html`
Health: `http://localhost:8080/actuator/health`
