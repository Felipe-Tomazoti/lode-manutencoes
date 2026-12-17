# Lode Manutenções

Sistema para gerenciamento de equipamentos de poços artesianos e controle de status de manutenção.

- **Backend:** Java 21 + Spring Boot + PostgreSQL (`api/`)
- **Frontend:** Vue 3 + TypeScript + Vite (`web/`)

---

## Como rodar com Docker (recomendado)

**Pré-requisitos:** Docker e Docker Compose.

1. *(Opcional)* Crie o arquivo `.env` na raiz a partir do exemplo caso queira alterar portas ou credenciais:
   ```bash
   cp .env.example .env
   ```

2. Suba todos os serviços (PostgreSQL, API e Frontend):
   ```bash
   docker compose up --build
   ```

3. Acesse a aplicação:
   - **Frontend:** http://localhost:5173
   - **API:** http://localhost:8080/api/equipamentos

Para encerrar os containers:
```bash
docker compose down
```

---

## Como rodar localmente (desenvolvimento)

**Pré-requisitos:** Java 21, Node.js 20+ e Docker (ou PostgreSQL 16 instalado localmente).

### 1. Banco de dados (PostgreSQL)
Na raiz do projeto, suba apenas o serviço do banco:
```bash
docker compose up -d db
```

### 2. Backend (`api/`)
```bash
cd api
cp .env.example .env   # opcional (os valores padrão já funcionam)
./mvnw spring-boot:run # Windows: .\mvnw.cmd spring-boot:run
```
A API ficará disponível em `http://localhost:8080`.

### 3. Frontend (`web/`)
Em outro terminal:
```bash
cd web
cp .env.example .env   # opcional (padrão: http://localhost:8080/api)
npm install
npm run dev
```
O frontend ficará disponível em `http://localhost:5173`.

---

## Executar os testes (Backend)

Na pasta `api/`:

```bash
# Apenas testes unitários de serviço (sem depender do banco)
./mvnw test -Dtest=EquipamentoServiceTest
```
