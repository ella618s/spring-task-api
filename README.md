# Task API

使用 Spring Boot 實作的任務管理 RESTful API，包含完整 CRUD、輸入驗證、全域例外處理，資料儲存於 PostgreSQL（Docker）。

這是我從 Android 開發轉向後端的學習專案，同時也有 Go 版本：[go-backend-lab](https://github.com/ella618s/go-backend-lab)。

## 技術

- Java 21、Spring Boot
- Spring Web、Spring Data JPA、Bean Validation
- PostgreSQL 16（Docker Compose）
- Maven

## 專案結構

```
com.example.taskapi
├── TaskController            # 接收 HTTP 請求、回傳結果
├── TaskService               # 業務邏輯
├── TaskRepository            # 資料庫存取（Spring Data JPA）
├── Task                      # Entity
└── GlobalExceptionHandler    # 集中處理驗證錯誤
```

## 如何執行

需要：JDK 21 以上、Docker。

```bash
# 1. 啟動資料庫（對外埠 5433）
docker compose up -d

# 2. 啟動應用程式
./mvnw spring-boot:run
```

服務啟動於 `http://localhost:8080`。

## API

| 方法 | 路徑 | 說明 |
|---|---|---|
| GET | /tasks | 查詢全部任務 |
| GET | /tasks/{id} | 查詢單一任務，不存在回 404 |
| POST | /tasks | 新增任務，標題空白回 400 |
| PUT | /tasks/{id} | 修改任務 |
| DELETE | /tasks/{id} | 刪除任務，成功回 204 |

### 範例

```bash
# 新增
curl -X POST http://localhost:8080/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"學 Spring Boot","done":false}'

# 輸入驗證失敗時的回應
# {"errors":{"title":"標題不可為空"},"message":"輸入資料有誤","status":400}
```

## 之後會加入

- [ ] Spring Security + JWT 認證
- [ ] 使用者只能存取自己的任務
- [ ] 單元測試與整合測試（JUnit、MockMvc）
- [ ] Redis 快取
- [ ] GitHub Actions 自動測試
- [ ] 專案整體 Docker 化

## 作者

Ella Liu｜Android／後端開發｜[GitHub](https://github.com/ella618s)