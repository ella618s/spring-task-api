# Task API

使用 Spring Boot 實作的任務管理 RESTful API，包含 JWT 認證、使用者資料隔離、輸入驗證、全域例外處理，資料儲存於 PostgreSQL（Docker）。

這是我從 Android 開發轉向後端的學習專案，同樣的需求我也用 Go 實作過一次：[go-backend-lab](https://github.com/ella618s/go-backend-lab)。

## 功能

- 使用者註冊與登入，密碼以 BCrypt 雜湊儲存
- 登入後簽發 JWT（HS256、2 小時有效），採無狀態認證（不使用 Session）
- 任務的新增、查詢、修改、刪除（CRUD）
- **資料隔離**：每位使用者只能存取自己的任務，存取他人任務一律回 404
- 輸入驗證與統一格式的錯誤回應

## 技術

- Java 21、Spring Boot
- Spring Web、Spring Security、Spring Data JPA、Bean Validation
- JJWT（JWT 簽發與驗證）
- PostgreSQL 16（Docker Compose）
- Maven

## 專案結構

```
com.example.taskapi
├── AuthController            # 註冊、登入
├── JwtService                # 簽發與驗證 JWT
├── JwtAuthFilter             # 從 Authorization 標頭解析 Token
├── SecurityConfig            # 安全規則、BCrypt、無狀態 Session
├── AppUser / AppUserRepository   # 使用者 Entity 與資料存取
├── TaskController            # 接收 HTTP 請求、回傳結果
├── TaskService               # 業務邏輯（依使用者過濾）
├── TaskRepository            # 資料庫存取（Spring Data JPA）
├── Task                      # 任務 Entity
└── GlobalExceptionHandler    # 集中處理驗證錯誤
```

## 如何執行

需要：JDK 21 以上、Docker。
# 執行測試（使用記憶體資料庫，不影響本機 PostgreSQL）
./mvnw test

```bash
# 1. 啟動資料庫（對外埠 5433）
docker compose up -d

# 2. 啟動應用程式
./mvnw spring-boot:run
```

服務啟動於 `http://localhost:8080`。

> 資料庫帳密與 JWT 密鑰僅為本機開發用的預設值。JWT 密鑰可用環境變數 `JWT_SECRET` 覆寫；正式環境應使用環境變數或密鑰管理服務，不應寫在程式碼中。

## API

### 認證（不需 Token）

| 方法 | 路徑 | 說明 |
|---|---|---|
| POST | /auth/register | 註冊。成功回 201，帳號重複回 409，密碼少於 6 碼回 400 |
| POST | /auth/login | 登入。成功回 200 與 token，帳號或密碼錯誤回 401 |

### 任務（需帶 `Authorization: Bearer <token>`）

| 方法 | 路徑 | 說明 |
|---|---|---|
| GET | /tasks | 查詢自己的全部任務 |
| GET | /tasks/{id} | 查詢單一任務，不存在或不屬於自己回 404 |
| POST | /tasks | 新增任務，標題空白回 400 |
| PUT | /tasks/{id} | 修改任務，不存在或不屬於自己回 404 |
| DELETE | /tasks/{id} | 刪除任務，成功回 204 |

未帶 Token 或 Token 無效，一律回 401。

### 使用範例

```bash
# 1. 註冊
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"ella","password":"123456"}'

# 2. 登入，取得 token
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"ella","password":"123456"}'
# {"token":"eyJ..."}

# 3. 帶 Token 新增任務
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"title":"學 Spring Boot","done":false}'

# 4. 查詢自己的任務
curl http://localhost:8080/tasks -H "Authorization: Bearer <token>"

# 輸入驗證失敗時的回應
# {"errors":{"title":"標題不可為空"},"message":"輸入資料有誤","status":400}
```

## 設計重點

- 註冊使用獨立的請求物件，不直接接收 Entity，避免使用者自行指定 id 等欄位
- 任務的 `ownerId` 由 Token 取得，不接受用戶端傳入，且不出現在回應中
- 帳號不存在與密碼錯誤回傳相同訊息，避免洩漏帳號是否存在
- 存取他人資料回 404 而非 403，不洩漏該資源是否存在

## 之後會加入

- [x] Spring Security + JWT 認證
- [x] 使用者只能存取自己的任務
- [x] 單元測試與整合測試（JUnit、MockMvc）
- [ ] Redis 快取
- [ ] GitHub Actions 自動測試
- [ ] 專案整體 Docker 化

## 作者

Ella Liu｜Android／後端開發｜[GitHub](https://github.com/ella618s)