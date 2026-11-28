# 員工座位管理系統

## 1. 專案介紹

這個專案主要是實作員工座位管理功能，讓使用者可以查看各樓層的座位使用情況，並進行座位分配、換位及清除。

前端使用 Vue 3 建立操作介面，後端使用 Spring Boot 提供 RESTful API，資料庫則使用 MySQL。資料的查詢與更新透過 Stored Procedure 進行。

系統會先暫存使用者選擇的座位，等按下「送出」後才更新資料庫，避免操作過程中直接修改資料。

## 2. 使用技術

| 項目 | 技術 |
|---|---|
| 前端 | Vue 3、Vite、JavaScript、CSS |
| 後端 | Java 21、Spring Boot、Spring JDBC |
| 資料庫 | MySQL 8 |
| 專案建置 | Maven |
| 版本控制 | Git、GitHub |

## 3. 系統功能

### 座位查詢

- 在同一個頁面顯示所有樓層及座位。
- 樓層和座位資料從資料庫讀取。
- 已佔用的座位會顯示員工編號。

座位使用三種顏色區分：

| 顏色 | 代表狀態 |
|---|---|
| 灰白色 | 空位 |
| 綠色 | 已選擇，尚未送出 |
| 淺紅色 | 已佔用 |

### 座位分配與換位

使用者可以透過下拉選單選擇員工，再點選空位進行分配。

如果員工原本已有座位，選擇新座位後，原本的座位會自動標記為「待清除」。只有按下「送出」，才會真正更新資料庫。

如果還沒有送出，也可以取消目前的選擇。

### 清除座位

選擇員工後，可以點選自己原本的座位，將座位標記為待清除。

確認送出後，該員工的座位欄位會更新為 `NULL`，原本的座位就會恢復空位。

### 座位衝突處理

每位員工最多只能分配一個座位。

如果選擇的座位已被其他員工使用，後端會拒絕更新，避免不同員工佔用同一個座位。

目前已測試座位衝突時回傳 HTTP `409 Conflict`。

## 4. 系統架構

本專案採用前後端分離方式開發。

目前的本機開發及測試流程如下：

```text
Browser
   |
   v
Nginx Web Server (8081)
   |
   | /api
   v
Spring Boot (8080)
   |
   +-- Controller
   +-- Service
   +-- Repository
   |
   | Stored Procedure
   v
MySQL Database
```

後端依照不同職責分為 Controller、Service、Repository 和 DTO。

- **Controller**：接收前端 API 請求。
- **Service**：處理座位異動流程及 Transaction。
- **Repository**：透過 JDBC 呼叫 Stored Procedure。
- **DTO**：接收座位異動時傳入的資料。

本專案使用 Nginx 作為 Web Server，提供 Vue 建置後的靜態檔案，並將 /api/ 請求轉送至 Spring Boot。Spring Boot 負責處理業務邏輯與資料庫操作，透過 Stored Procedure 存取 MySQL。

## 5. 專案結構

```text
seat-demo/
├── DB/
│   ├── 01_create_database.sql
│   ├── 02_create_tables.sql
│   ├── 03_stored_procedures.sql
│   └── 04_seed_data.sql
│
├── frontend/
│   ├── src/
│   │   ├── App.vue
│   │   ├── main.js
│   │   └── style.css
│   ├── package.json
│   └── vite.config.js
│
├── src/
│   └── main/
│       ├── java/com/example/seat_demo/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│           └── application.properties
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 6. 環境需求

執行本專案需要準備以下環境：

- JDK 21
- MySQL 8
- Node.js 24
- npm

後端使用 Maven Wrapper，因此通常不需要另外安裝 Maven。

以下以 Windows PowerShell 為例說明執行方式。

## 7. 建立資料庫

### 7.1 匯入 SQL

先使用具有資料庫管理權限的帳號登入 MySQL：

```powershell
mysql --default-character-set=utf8mb4 -u root -p
```

接著依照順序執行 `DB` 資料夾中的 SQL 檔案。

請將以下路徑改成自己下載專案的位置：

```sql
SOURCE C:/your-path/seat-demo/DB/01_create_database.sql;

USE seat_demo;

SOURCE C:/your-path/seat-demo/DB/02_create_tables.sql;

SOURCE C:/your-path/seat-demo/DB/03_stored_procedures.sql;

SOURCE C:/your-path/seat-demo/DB/04_seed_data.sql;
```

四份 SQL 的用途：

| 檔案 | 用途 |
|---|---|
| `01_create_database.sql` | 建立資料庫 |
| `02_create_tables.sql` | 建立員工及座位資料表 |
| `03_stored_procedures.sql` | 建立查詢及更新座位的 Stored Procedure |
| `04_seed_data.sql` | 匯入測試資料 |

測試資料包含四個樓層、每樓四個座位，以及三位測試員工。

`04_seed_data.sql` 只需要在初始化時執行一次，重複匯入可能會發生資料重複錯誤。

### 7.2 建立資料庫使用者

Spring Boot 使用 `seat_app` 帳號連接 MySQL。

可以使用資料庫管理者帳號執行：

```sql
CREATE USER 'seat_app'@'localhost'
IDENTIFIED BY 'YOUR_PASSWORD';

GRANT EXECUTE ON seat_demo.*
TO 'seat_app'@'localhost';
```

請將 `YOUR_PASSWORD` 改成自行設定的密碼。

應用程式使用 Stored Procedure 存取資料庫，不直接對資料表執行查詢或更新。

## 8. 啟動後端

### 8.1 設定資料庫密碼

專案沒有將資料庫密碼直接寫在 `application.properties` 中，而是透過環境變數取得。

請開啟 PowerShell，進入專案根目錄：

```powershell
cd C:\your-path\seat-demo
```

設定環境變數：

```powershell
$securePassword = Read-Host "請輸入 seat_app 密碼" -AsSecureString
$env:SEAT_DB_PASSWORD = (New-Object System.Net.NetworkCredential("", $securePassword)).Password
```

這裡輸入的密碼需要與前面建立 `seat_app` 時使用的密碼相同。

### 8.2 執行 Spring Boot

在同一個 PowerShell 終端機執行：

```powershell
.\mvnw.cmd spring-boot:run
```

後端預設執行於：

http://localhost:8080

可以透過以下網址測試座位 API：

http://localhost:8080/api/seats/all

如果能正常顯示座位 JSON 資料，就代表後端已經成功連接資料庫。

## 9. 啟動前端

另外開啟一個終端機，進入 `frontend` 資料夾：

```powershell
cd C:\your-path\seat-demo\frontend
```

安裝所需套件：

```powershell
npm.cmd install
```

啟動前端：

```powershell
npm.cmd run dev
```

開啟瀏覽器：

http://localhost:5173

使用前請確認 MySQL 和 Spring Boot 都已啟動。

## 10. 使用 Nginx 啟動前端

除了使用 Vite 開發伺服器之外，本專案也提供 Nginx 設定範例，用來測試 Web Server、Application Server 和 Database 三層架構。

### 10.1 建置 Vue

進入 `frontend` 資料夾：

```powershell
cd frontend
npm.cmd install
npm.cmd run build
```

完成後會產生 `frontend/dist` 資料夾。

### 10.2 設定 Nginx

下載並解壓縮 Windows 版 Nginx。

將專案 `deploy/nginx-seat-server.conf` 中的 `server` 區塊加入 Nginx 的 `conf/nginx.conf`，並修改 `root` 為實際的 `frontend/dist` 絕對路徑。

Nginx 使用 `8081` Port 提供前端網頁，並將 `/api/` 請求轉送至 Spring Boot 的 `8080` Port。

### 10.3 啟動與測試

先確認 MySQL 和 Spring Boot 已啟動。

在 Nginx 安裝目錄執行：

```powershell
.\nginx.exe -t
.\nginx.exe
```

如果 Nginx 已經啟動且修改了設定，可以使用：

```powershell
.\nginx.exe -s reload
```

接著開啟：

- 網頁：http://localhost:8081
- 座位 API：http://localhost:8081/api/seats/all

確認所有樓層可以正常顯示，也可以進行座位分配、換位與清除。

此配置主要用於 Windows 本機測試，並非正式對外服務的部署環境。

## 11. API 說明

| HTTP 方法 | API | 功能 |
|---|---|---|
| GET | `/api/seats/all` | 查詢所有樓層的座位 |
| GET | `/api/seats?floor=1` | 查詢指定樓層的座位 |
| GET | `/api/employees` | 查詢員工清單 |
| PUT | `/api/employees/{empId}/seat` | 分配、更換或清除員工座位 |

### 座位更新範例

將員工 `00003` 分配到座位編號 `11`：

```http
PUT /api/employees/00003/seat
Content-Type: application/json
```

```json
{
  "seatSeq": 11
}
```

如果要清除座位：

```json
{
  "seatSeq": null
}
```

更新成功後回傳 HTTP `204 No Content`。

若座位已被其他員工佔用，則回傳 HTTP `409 Conflict`。

## 12. 功能測試

完成前後端啟動後，可以依照以下方式測試。

### 測試一：分配座位

1. 選擇員工 `00003`。
2. 點選一個空位，確認座位變成綠色。
3. 按下「送出」。
4. 確認座位變成紅色，並顯示員工編號。

### 測試二：更換座位

1. 選擇已經有座位的員工 `00001`。
2. 點選另一個空位。
3. 確認原本的座位標示為「待清除」。
4. 按下「送出」。
5. 確認原本座位恢復空位，新座位顯示員工編號。

### 測試三：清除座位

1. 選擇已有座位的員工。
2. 點選自己目前的座位。
3. 確認畫面顯示「待清除」。
4. 按下「送出」。
5. 確認座位恢復為空位。

### 測試四：座位衝突

已被其他員工佔用的座位無法直接在前端選取。

後端也會檢查座位是否已被占用，若發生衝突則拒絕更新。

## 13. 其他實作說明

- 資料查詢與更新透過 Stored Procedure 進行。
- JDBC 使用參數綁定，避免直接拼接 SQL 字串。
- Service 層使用 `@Transactional` 管理資料庫異動。
- 資料庫使用唯一性限制，避免座位被重複分配。
- 前端使用 Vue 的文字插值顯示資料，沒有直接插入來自資料庫的 HTML。
- 資料庫密碼透過環境變數設定，不放入 GitHub。

目前主要完成座位管理及本機測試功能，尚未加入使用者登入、身分授權及正式部署環境。