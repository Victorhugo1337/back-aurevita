# Aurevita API

Back-end B2B para distribuição de suplementos — API REST em **Spring Boot 4** integrada ao banco **SQL Server** existente (`aurevita_brain`).

O front-end (Vite + TypeScript) fica em **repositório separado** e consome esta API via HTTP.

---

## Stack

| Tecnologia | Versão / uso |
|------------|----------------|
| Java | 21+ |
| Spring Boot | 4.0.6 |
| SQL Server | Banco existente (schema **não** é criado pelo Hibernate) |
| JWT | Autenticação stateless |
| MapStruct | DTOs |
| SpringDoc | Swagger UI |
| MinIO | Upload de imagens (opcional, S3-compatible) |

---

## Estrutura do repositório

```
api-aurevita/
├── README.md
├── api/                          # Projeto Spring Boot (Maven)
│   ├── src/main/java/com/aurevita/api/
│   │   ├── config/               # OpenAPI, JPA, CORS
│   │   ├── security/             # JWT, filtros
│   │   ├── common/               # ApiResponse, exceções, validações
│   │   ├── storage/              # MinIO
│   │   └── modules/              # auth, user, product, order, ...
│   ├── src/main/resources/
│   │   └── application.properties
│   ├── docker-compose.yml        # MinIO local (opcional)
│   ├── mvnw / mvnw.cmd
│   └── pom.xml
```

---

## Pré-requisitos

- **JDK 21+** (ex.: `C:\Users\supor\.jdks\openjdk-26`)
- **Maven** (ou use `./mvnw.cmd` incluído no projeto)
- **SQL Server** rodando com o banco `aurevita_brain` já criado e populado
- **MinIO** (opcional) — apenas para upload de imagens de produto

---

## Configuração

Edite `api/src/main/resources/application.properties` ou use variáveis de ambiente:

| Variável | Descrição | Default |
|----------|-----------|---------|
| `DB_PASSWORD` | Senha do SQL Server | `2026` |
| `JWT_SECRET` | Chave JWT (mín. 32 caracteres) | ver arquivo |
| `STORAGE_ENDPOINT` | URL do MinIO | `http://localhost:9000` |
| `STORAGE_BUCKET` | Bucket de mídia | `presence-media` |

Conexão padrão:

```
jdbc:sqlserver://localhost:1433;databaseName=aurevita_brain;encrypt=true;trustServerCertificate=true
```

> **Importante:** `spring.jpa.hibernate.ddl-auto=none` — a API **mapeia** o banco existente e **nunca** recria o schema.

---

## Como rodar

### 1. API

```powershell
$env:JAVA_HOME = "C:\Users\supor\.jdks\openjdk-26"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
cd api

# Compilar
.\mvnw.cmd clean package -DskipTests

# Subir (recomendado — evita problemas do DevTools)
java -jar target\api-0.0.1-SNAPSHOT.jar

# Alternativa em desenvolvimento
.\mvnw.cmd spring-boot:run
```

- API: http://localhost:8080  
- Swagger: http://localhost:8080/swagger-ui.html  

### 2. MinIO (opcional)

```powershell
cd api
docker compose up -d
```

Console MinIO: http://localhost:9001 (`minioadmin` / `minioadmin`)

---

## Autenticação

```http
POST /auth/login
Content-Type: application/json

{
  "email": "admin@aurevita.com",
  "password": "123@Mudar"
}
```

Resposta (envelope padrão):

```json
{
  "success": true,
  "data": {
    "token": "eyJ...",
    "type": "Bearer",
    "userId": 1,
    "email": "admin@aurevita.com",
    "name": "Admin Victor",
    "role": "ADMIN",
    "idSeniorDirector": null,
    "idDirector": null,
    "idDistributor": null,
    "idRepresentant": null,
    "expiresIn": 7200
  }
}
```

**Perfil autenticado:** `GET /auth/me` retorna os mesmos IDs hierárquicos (use no checkout e filtros automáticos).

Demais rotas exigem:

```http
Authorization: Bearer <token>
```

**Papéis:** `ADMIN`, `SENIOR`, `DIRECTOR`, `DISTRIBUTOR`, `REPRESENTANT`

**Senhas:** armazenadas em **texto plano** no banco (requisito do projeto). No cadastro de usuário via API, a senha deve ter maiúscula, número e caractere especial.

---

## Principais endpoints

| Módulo | Base | Observação |
|--------|------|------------|
| Auth | `POST /auth/login`, `GET /auth/me` | Perfil + IDs hierárquicos |
| Dashboard | `GET /dashboard/summary` | Escopo automático por role |
| Produtos | `GET /products?category=&search=&page=&size=` | Filtros server-side |
| Produtos | `GET /products/categories` | Slug → label |
| Produtos | `POST/PUT/DELETE /products` | **ADMIN** |
| Pedidos | `POST /orders/search` | Escopo automático por JWT |
| Pedidos | `GET /orders/{id}` | Com itens; 403 fora do escopo |
| Pedidos | `POST /orders` | `Idempotency-Key` + `typeApprove: AUTO` |
| Admin | `GET /admin/network-summary` | Contagens rede B2B (**ADMIN**) |
| Filiais | `GET /branches` | |
| Hierarquia | `/senior-directors`, `/directors`, `/distributors`, `/representants` | |
| Movimentos | `GET /movements` | Estoque |

### Escopo por role (segurança no back-end)

| Role | Vê pedidos de… |
|------|----------------|
| ADMIN | Todos |
| SENIOR | `idSeniorDirector` do usuário |
| DIRECTOR | `idDirector` do usuário |
| DISTRIBUTOR | `idDistributor` do usuário |
| REPRESENTANT | `idRepresentant` do usuário |

### Checkout (`POST /orders`)

Header obrigatório: `Idempotency-Key: <uuid>`

```json
{
  "typeApprove": "AUTO",
  "items": [{ "idProduct": 1, "quantity": 2, "idPrice": 5 }]
}
```

IDs de filial/representante/distribuidor são **preenchidos automaticamente** a partir do JWT quando omitidos.

### Credenciais de demo

| Perfil | E-mail | Senha | Painel front |
|--------|--------|-------|--------------|
| ADMIN | `admin@aurevita.com` | `123@Mudar` | `/admin` |
| DISTRIBUTOR | `dist.capital@aurevita.com` | `123@Mudar` | `/app` |
| REPRESENTANT | `rep.joao@aurevita.com` | `123@Mudar` | `/app` |

Documentação completa no Swagger após subir a API.

---

## Integração com o front-end

Configure no projeto Vite:

```env
VITE_API_URL=http://localhost:8080
```

Padrão de resposta:

```typescript
type ApiResponse<T> = {
  success: boolean;
  data?: T;
  message?: string;
  errors?: string[];
};
```

CORS liberado para `http://localhost:*`, `http://127.0.0.1:*` e `https://*.vercel.app`.

---

## Testes

```powershell
cd api
.\mvnw.cmd test
```

> Testes de integração (`AuthControllerTest`) dependem do SQL Server real.

---

## Git — como versionar este projeto

**Recomendado:** criar o repositório **aqui mesmo**, na pasta `api-aurevita`, sem copiar para outro lugar.

```powershell
cd "C:\Users\supor\OneDrive\Documentos\api-aurevita"

# Só se ainda NÃO existir .git nesta pasta:
git init
git add .
git commit -m "feat: API Aurevita B2B — Spring Boot + SQL Server"

# Crie o repo vazio no GitHub e conecte:
git remote add origin https://github.com/SEU_USUARIO/api-aurevita.git
git branch -M main
git push -u origin main
```

**Não use** o Git inicializado na pasta home do usuário (`C:\Users\supor`) — isso incluiria arquivos pessoais no commit. O repositório deve ficar **somente** em `api-aurevita/`.

---

## Roadmap / melhorias pendentes

- [x] Escopo de dados por papel
- [x] `GET /auth/me` e dashboard
- [x] Filtros de produtos server-side
- [ ] `GET /orders/{id}/history` (histórico do trigger)
- [ ] BCrypt ou política de senha em produção
- [ ] Refresh token JWT
- [ ] Testes com banco em memória / Testcontainers
- [ ] CI (GitHub Actions)

---

## Licença

Projeto privado — Aurevita.
