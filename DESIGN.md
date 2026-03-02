# API-EXP アプリケーション設計書

## 1. プロジェクト概要

### 1.1 目的
銀行口座管理システムのエクスペリエンス系API（api-exp）を構築する。API-PROC（プロセス系API）と連携し、顧客向けの口座情報照会および振込機能を提供する。

### 1.2 技術スタック
- **Java**: 21
- **アプリケーションサーバー**: OpenLiberty
- **データベース**: なし（RDBへの直接アクセスは行わない）
- **フレームワーク**: Jakarta EE 10（Springは使用しない）
- **データ形式**: JSON
- **実行環境**: コンテナ（Docker）およびWindowsローカル
- **外部連携**: API-PROC（HTTPクライアント経由）

### 1.3 設計方針
- シンプルな実装を優先
- RDBへの直接アクセスは行わず、すべてAPI-PROC経由でデータ取得
- テストコードは作成しない
- エラーハンドリングは統一的に実装
- API-PROCとの通信にはJakarta REST Clientを使用

---

## 2. システム構成

### 2.1 アーキテクチャ図

```mermaid
graph TB
    Client[クライアント]
    APIEXP[API-EXP<br/>OpenLiberty:9082]
    APIPROC[API-PROC<br/>OpenLiberty:9081]
    DB[(PostgreSQL<br/>bankdb)]
    
    Client -->|HTTP/JSON| APIEXP
    APIEXP -->|HTTP/JSON| APIPROC
    APIPROC -->|JDBC| DB
    
    subgraph API-EXP レイヤー構成
        Resource[Resource層<br/>REST API]
        Service[Service層<br/>ビジネスロジック]
        Client_Layer[Client層<br/>API-PROC連携]
        DTO[DTO層<br/>データ転送]
    end
    
    Resource --> Service
    Service --> Client_Layer
    Service --> DTO
```

### 2.2 レイヤー構成

| レイヤー | 責務 | パッケージ |
|---------|------|-----------|
| Resource | REST APIエンドポイント、リクエスト/レスポンス処理 | `jp.sample.resource` |
| DTO | データ転送オブジェクト | `jp.sample.dto` |
| Service | ビジネスロジック、データ加工（マスキング等） | `jp.sample.service` |
| Client | API-PROC連携クライアント | `jp.sample.client` |
| Exception | 例外クラス | `jp.sample.exception` |

### 2.3 ポート・エンドポイント設定

| 項目 | 設定値 |
|-----|--------|
| HTTPポート | 9082 |
| HTTPSポート | 9444 |
| コンテキストルート | `/api-exp` |
| APIベースパス | `/api` |
| 完全なベースURL | `http://localhost:9082/api-exp/api` |

---

## 3. API仕様

### 3.1 共通仕様

#### 3.1.1 リクエスト/レスポンス形式
- **Content-Type**: `application/json`
- **文字エンコーディング**: UTF-8

#### 3.1.2 エラーレスポンス形式

すべてのエラーは以下の形式で返却：

```json
{
  "errorCode": "0001",
  "errorMessage": "エラーの詳細メッセージ"
}
```

#### 3.1.3 エラーコード一覧

| コード | 説明 | HTTPステータス |
|-------|------|---------------|
| 0001 | CIF番号が見つかりません | 404 |
| 0002 | 口座情報の取得に失敗しました | 404 |
| 0003 | 残高情報の取得に失敗しました | 500 |
| 0004 | 入出金履歴の取得に失敗しました | 500 |
| 0005 | 振込処理に失敗しました | 400 |
| 0006 | 必須パラメータが不足しています | 400 |
| 0007 | API-PROCとの通信に失敗しました | 503 |
| 9999 | システムエラーが発生しました | 500 |

---

### 3.2 口座機能

#### 3.2.1 口座情報取得API

**エンドポイント**
```
GET /api-exp/api/account/info?cifNumber={cifNumber}
```

**リクエストパラメータ**

| パラメータ名 | 型 | 必須 | 説明 |
|------------|-----|------|------|
| cifNumber | String | ○ | CIF番号（10桁） |

**レスポンス（成功時）**

```json
{
  "accountName": "山田太郎",
  "branchCode": "001",
  "accountNumber": "***4567",
  "balance": 1000000.00,
  "transactions": [
    {
      "transactionDate": "2026-02-15T10:30:00",
      "transactionType": "入金",
      "amount": 50000.00,
      "comment": "給与振込"
    },
    {
      "transactionDate": "2026-02-14T14:20:00",
      "transactionType": "出金",
      "amount": -10000.00,
      "comment": "ATM出金"
    }
  ]
}
```

**レスポンス項目**

| 項目名 | 型 | 説明 |
|-------|-----|------|
| accountName | String | 口座名義 |
| branchCode | String | 支店番号（3桁） |
| accountNumber | String | 口座番号（上3桁マスキング、例：***4567） |
| balance | BigDecimal | 残高 |
| transactions | Array | 入出金リスト（直近30日分） |
| transactions[].transactionDate | String | 入出金日時（ISO 8601形式） |
| transactions[].transactionType | String | 入出金区別（"入金" または "出金"） |
| transactions[].amount | BigDecimal | 金額（入金は正、出金は負） |
| transactions[].comment | String | コメント |

**処理フロー**

```mermaid
sequenceDiagram
    participant Client
    participant APIEXP as API-EXP
    participant APIPROC as API-PROC
    
    Client->>APIEXP: GET /account/info?cifNumber=xxx
    APIEXP->>APIPROC: GET /cif/account?cifNumber=xxx
    APIPROC-->>APIEXP: branchCode, accountNumber
    
    APIEXP->>APIPROC: GET /accounts/info?branchCode=xxx&accountNumber=xxx
    APIPROC-->>APIEXP: accountName
    
    APIEXP->>APIPROC: GET /accounts/balance?branchCode=xxx&accountNumber=xxx
    APIPROC-->>APIEXP: balance
    
    APIEXP->>APIPROC: GET /accounts/history?branchCode=xxx&accountNumber=xxx&startDate=xxx&endDate=xxx
    APIPROC-->>APIEXP: histories[]
    
    Note over APIEXP: 口座番号マスキング処理<br/>入出金区別変換処理
    
    APIEXP-->>Client: 統合レスポンス
```

**ビジネスロジック**
1. CIF番号から支店番号・口座番号を取得（API-PROC: `/cif/account`）
2. 口座名義を取得（API-PROC: `/accounts/info`）
3. 残高を取得（API-PROC: `/accounts/balance`）
4. 入出金履歴を取得（API-PROC: `/accounts/history`）
   - 日付範囲：当日から過去30日分
   - startDate: 当日 - 30日
   - endDate: 当日
5. 口座番号の上3桁を`***`でマスキング
6. 入出金区別を変換
   - amount > 0 → "入金"
   - amount < 0 → "出金"

---

### 3.3 振込機能

#### 3.3.1 行内振込API

**エンドポイント**
```
POST /api-exp/api/transfer/internal
```

**リクエストボディ**

```json
{
  "cifNumber": "1234567890",
  "destBranchCode": "002",
  "destAccountNumber": "7654321",
  "amount": 10000
}
```

**リクエスト項目**

| 項目名 | 型 | 必須 | 説明 |
|-------|-----|------|------|
| cifNumber | String | ○ | CIF番号（10桁） |
| destBranchCode | String | ○ | 宛先支店番号（3桁） |
| destAccountNumber | String | ○ | 宛先口座番号（7桁） |
| amount | BigDecimal | ○ | 振込金額（正の数） |

**レスポンス（成功時）**

```json
{
  "status": 0
}
```

**レスポンス項目**

| 項目名 | 型 | 説明 |
|-------|-----|------|
| status | Integer | 処理ステータス（0：成功） |

**処理フロー**

```mermaid
sequenceDiagram
    participant Client
    participant APIEXP as API-EXP
    participant APIPROC as API-PROC
    
    Client->>APIEXP: POST /transfer/internal
    Note over APIEXP: リクエスト検証
    
    APIEXP->>APIPROC: GET /cif/account?cifNumber=xxx
    APIPROC-->>APIEXP: branchCode, accountNumber
    
    APIEXP->>APIPROC: POST /transfer/internal<br/>{branchCode, accountNumber, destBranchCode, destAccountNumber, amount}
    APIPROC-->>APIEXP: {status: 0}
    
    APIEXP-->>Client: {status: 0}
```

**ビジネスロジック**
1. リクエストパラメータの検証
2. CIF番号から振込元の支店番号・口座番号を取得（API-PROC: `/cif/account`）
3. API-PROCの行内振込APIを呼び出し（API-PROC: `/transfer/internal`）
4. 処理結果を返却

---

#### 3.3.2 他行振込API

**エンドポイント**
```
POST /api-exp/api/transfer/external
```

**リクエストボディ**

```json
{
  "cifNumber": "1234567890",
  "destBankCode": "0005",
  "destBranchCode": "123",
  "destAccountNumber": "9876543",
  "amount": 50000
}
```

**リクエスト項目**

| 項目名 | 型 | 必須 | 説明 |
|-------|-----|------|------|
| cifNumber | String | ○ | CIF番号（10桁） |
| destBankCode | String | ○ | 宛先銀行コード（4桁） |
| destBranchCode | String | ○ | 宛先支店番号（3桁） |
| destAccountNumber | String | ○ | 宛先口座番号（7桁） |
| amount | BigDecimal | ○ | 振込金額（正の数） |

**レスポンス（成功時）**

```json
{
  "status": 0
}
```

**レスポンス項目**

| 項目名 | 型 | 説明 |
|-------|-----|------|
| status | Integer | 処理ステータス（0：成功） |

**処理フロー**

```mermaid
sequenceDiagram
    participant Client
    participant APIEXP as API-EXP
    participant APIPROC as API-PROC
    
    Client->>APIEXP: POST /transfer/external
    Note over APIEXP: リクエスト検証
    
    APIEXP->>APIPROC: GET /cif/account?cifNumber=xxx
    APIPROC-->>APIEXP: branchCode, accountNumber
    
    APIEXP->>APIPROC: POST /transfer/external<br/>{branchCode, accountNumber, destBankCode, destBranchCode, destAccountNumber, amount}
    APIPROC-->>APIEXP: {status: 0}
    
    APIEXP-->>Client: {status: 0}
```

**ビジネスロジック**
1. リクエストパラメータの検証
2. CIF番号から振込元の支店番号・口座番号を取得（API-PROC: `/cif/account`）
3. API-PROCの他行振込APIを呼び出し（API-PROC: `/transfer/external`）
4. 処理結果を返却

---

## 4. 実装設計

### 4.1 パッケージ構成

```
src/main/java/jp/sample/
├── rest/
│   └── RestApplication.java          # JAX-RS Application
├── resource/
│   ├── AccountResource.java          # 口座情報API
│   └── TransferResource.java         # 振込API
├── service/
│   ├── AccountService.java           # 口座情報サービス
│   └── TransferService.java          # 振込サービス
├── client/
│   ├── ApiProcClient.java            # API-PROCクライアント（インターフェース）
│   └── ApiProcClientImpl.java        # API-PROCクライアント実装
├── dto/
│   ├── request/
│   │   ├── InternalTransferRequest.java
│   │   └── ExternalTransferRequest.java
│   ├── response/
│   │   ├── AccountInfoResponse.java
│   │   ├── TransactionItem.java
│   │   ├── TransferResponse.java
│   │   └── ErrorResponse.java
│   └── apiproc/                      # API-PROC用DTO
│       ├── CifAccountResponse.java
│       ├── AccountNameResponse.java
│       ├── BalanceResponse.java
│       ├── TransactionHistoryResponse.java
│       ├── TransactionHistoryItem.java
│       ├── InternalTransferRequest.java
│       ├── ExternalTransferRequest.java
│       └── StatusResponse.java
└── exception/
    └── BusinessException.java        # ビジネス例外
```

### 4.2 クラス設計

#### 4.2.1 Resource層

**AccountResource.java**
```java
@Path("/account")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AccountResource {
    @Inject
    private AccountService accountService;
    
    @GET
    @Path("/info")
    public Response getAccountInfo(@QueryParam("cifNumber") String cifNumber);
}
```

**TransferResource.java**
```java
@Path("/transfer")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TransferResource {
    @Inject
    private TransferService transferService;
    
    @POST
    @Path("/internal")
    public Response internalTransfer(InternalTransferRequest request);
    
    @POST
    @Path("/external")
    public Response externalTransfer(ExternalTransferRequest request);
}
```

#### 4.2.2 Service層

**AccountService.java**
- `getAccountInfo(String cifNumber)`: 口座情報取得
  - CIF番号から口座情報を取得
  - 複数のAPI-PROC呼び出しを統合
  - 口座番号マスキング処理
  - 入出金区別変換処理

**TransferService.java**
- `internalTransfer(InternalTransferRequest request)`: 行内振込
- `externalTransfer(ExternalTransferRequest request)`: 他行振込

#### 4.2.3 Client層

**ApiProcClient.java**（インターフェース）
```java
public interface ApiProcClient {
    CifAccountResponse getCifAccount(String cifNumber);
    AccountNameResponse getAccountName(String branchCode, String accountNumber);
    BalanceResponse getBalance(String branchCode, String accountNumber);
    TransactionHistoryResponse getHistory(String branchCode, String accountNumber, 
                                         String startDate, String endDate);
    StatusResponse internalTransfer(InternalTransferRequest request);
    StatusResponse externalTransfer(ExternalTransferRequest request);
}
```

**ApiProcClientImpl.java**
- Jakarta REST Clientを使用してAPI-PROCと通信
- エラーハンドリング（タイムアウト、接続エラー等）
- レスポンスのJSON→DTOマッピング

### 4.3 データ変換仕様

#### 4.3.1 口座番号マスキング
- **入力**: `1234567`（7桁）
- **出力**: `***4567`（上3桁を`***`に置換）
- **実装**: `String.substring()`を使用

#### 4.3.2 入出金区別変換
- **API-PROCのamount値**:
  - 正の値（例：50000.00）→ 入金
  - 負の値（例：-10000.00）→ 出金
- **API-EXPの出力**:
  - `transactionType`: "入金" または "出金"
  - `amount`: 絶対値を使用（常に正の値）

#### 4.3.3 日付範囲計算
- **当日**: `LocalDate.now()`
- **30日前**: `LocalDate.now().minusDays(30)`
- **フォーマット**: `yyyy-MM-dd`（例：2026-02-15）

---

## 5. 設定ファイル

### 5.1 server.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<server description="api-exp server">
    <featureManager>
        <feature>jakartaee-10.0</feature>
        <feature>mpRestClient-3.0</feature>
    </featureManager>

    <httpEndpoint id="defaultHttpEndpoint"
                  host="*"
                  httpPort="9082"
                  httpsPort="9444" />

    <applicationManager autoExpand="true"/>

    <webApplication contextRoot="/api-exp" location="api-exp.war" />

    <!-- API-PROC接続設定 -->
    <variable name="api.proc.base.url" defaultValue="http://localhost:9081/api-proc/api" />
    <variable name="api.proc.connect.timeout" defaultValue="5000" />
    <variable name="api.proc.read.timeout" defaultValue="10000" />

    <ssl id="defaultSSLConfig" trustDefaultCerts="true" />
</server>
```

### 5.2 pom.xml（追加依存関係）

```xml
<dependencies>
    <!-- Jakarta EE API -->
    <dependency>
        <groupId>jakarta.platform</groupId>
        <artifactId>jakarta.jakartaee-api</artifactId>
        <version>10.0.0</version>
        <scope>provided</scope>
    </dependency>
    
    <!-- MicroProfile REST Client -->
    <dependency>
        <groupId>org.eclipse.microprofile.rest.client</groupId>
        <artifactId>microprofile-rest-client-api</artifactId>
        <version>3.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

---

## 6. 実行環境

### 6.1 Docker構成

**Dockerfile**
```dockerfile
FROM icr.io/appcafe/open-liberty:full-java21-openj9-ubi

COPY --chown=1001:0 target/api-exp.war /config/apps/
COPY --chown=1001:0 src/main/liberty/config/server.xml /config/

RUN configure.sh
```

**docker-compose.yml**
```yaml
version: '3.8'

services:
  api-exp:
    build: .
    ports:
      - "9082:9082"
      - "9444:9444"
    environment:
      - api.proc.base.url=http://api-proc:9081/api-proc/api
    depends_on:
      - api-proc
    networks:
      - bank-network

  api-proc:
    image: api-proc:1.0
    ports:
      - "9081:9081"
    networks:
      - bank-network

networks:
  bank-network:
    driver: bridge
```

### 6.2 ローカル実行

**前提条件**
- Java 21
- Maven 3.8+
- API-PROCが起動していること（http://localhost:9081）

**起動手順**
```bash
# 1. ビルド
mvnw clean package

# 2. 開発モードで起動
mvnw liberty:dev

# 3. 動作確認
curl "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890"
```

---

## 7. エラーハンドリング

### 7.1 例外処理フロー

```mermaid
graph TD
    A[リクエスト受信] --> B{パラメータ検証}
    B -->|NG| C[400 Bad Request]
    B -->|OK| D[Service層処理]
    D --> E{API-PROC呼び出し}
    E -->|接続エラー| F[503 Service Unavailable]
    E -->|タイムアウト| F
    E -->|404 Not Found| G[404 Not Found]
    E -->|その他エラー| H[500 Internal Server Error]
    E -->|成功| I[データ加工]
    I --> J[200 OK]
```

### 7.2 例外クラス

**BusinessException.java**
```java
public class BusinessException extends RuntimeException {
    private final String errorCode;
    
    // エラーコード定数
    public static final String ERROR_CIF_NOT_FOUND = "0001";
    public static final String ERROR_ACCOUNT_NOT_FOUND = "0002";
    public static final String ERROR_BALANCE_FAILED = "0003";
    public static final String ERROR_HISTORY_FAILED = "0004";
    public static final String ERROR_TRANSFER_FAILED = "0005";
    public static final String ERROR_MISSING_PARAMETER = "0006";
    public static final String ERROR_API_PROC_CONNECTION = "0007";
    public static final String ERROR_SYSTEM = "9999";
}
```

### 7.3 エラーレスポンスマッピング

| 例外 | HTTPステータス | エラーコード |
|-----|---------------|------------|
| CIF番号不存在 | 404 | 0001 |
| 口座情報取得失敗 | 404 | 0002 |
| 残高取得失敗 | 500 | 0003 |
| 履歴取得失敗 | 500 | 0004 |
| 振込失敗 | 400 | 0005 |
| パラメータ不足 | 400 | 0006 |
| API-PROC接続失敗 | 503 | 0007 |
| システムエラー | 500 | 9999 |

---

## 8. セキュリティ考慮事項

### 8.1 データマスキング
- 口座番号の上3桁を`***`でマスキング
- 実装場所：`AccountService.maskAccountNumber()`

### 8.2 入力検証
- CIF番号：10桁の数字
- 支店番号：3桁の数字
- 口座番号：7桁の数字
- 銀行コード：4桁の数字
- 金額：正の数値

### 8.3 通信セキュリティ
- 本番環境ではHTTPSを使用
- API-PROCとの通信もHTTPS推奨

---

## 9. 開発・デプロイ手順

### 9.1 開発フロー

1. **環境準備**
   - Java 21インストール
   - Maven 3.8+インストール
   - API-PROCを起動

2. **ビルド**
   ```bash
   mvnw clean package
   ```

3. **ローカル実行**
   ```bash
   mvnw liberty:dev
   ```

4. **動作確認**
   - 口座情報取得: `GET http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890`
   - 行内振込: `POST http://localhost:9082/api-exp/api/transfer/internal`
   - 他行振込: `POST http://localhost:9082/api-exp/api/transfer/external`

### 9.2 Docker実行

1. **ビルド**
   ```bash
   mvnw clean package
   docker build -t api-exp:1.0 .
   ```

2. **起動**
   ```bash
   docker-compose up -d
   ```

3. **ログ確認**
   ```bash
   docker-compose logs -f api-exp
   ```

---

## 10. テストシナリオ

### 10.1 口座情報取得API

**正常系**
```bash
# リクエスト
curl -X GET "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890"

# 期待レスポンス（200 OK）
{
  "accountName": "山田太郎",
  "branchCode": "001",
  "accountNumber": "***4567",
  "balance": 1000000.00,
  "transactions": [...]
}
```

**異常系：CIF番号不存在**
```bash
# リクエスト
curl -X GET "http://localhost:9082/api-exp/api/account/info?cifNumber=9999999999"

# 期待レスポンス（404 Not Found）
{
  "errorCode": "0001",
  "errorMessage": "CIF番号が見つかりません"
}
```

### 10.2 行内振込API

**正常系**
```bash
# リクエスト
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" \
  -H "Content-Type: application/json" \
  -d '{
    "cifNumber": "1234567890",
    "destBranchCode": "002",
    "destAccountNumber": "7654321",
    "amount": 10000
  }'

# 期待レスポンス（200 OK）
{
  "status": 0
}
```

### 10.3 他行振込API

**正常系**
```bash
# リクエスト
curl -X POST "http://localhost:9082/api-exp/api/transfer/external" \
  -H "Content-Type: application/json" \
  -d '{
    "cifNumber": "1234567890",
    "destBankCode": "0005",
    "destBranchCode": "123",
    "destAccountNumber": "9876543",
    "amount": 50000
  }'

# 期待レスポンス（200 OK）
{
  "status": 0
}
```

---

## 11. 付録

### 11.1 API-PROC連携エンドポイント一覧

| API-PROC エンドポイント | メソッド | 用途 |
|----------------------|---------|------|
| `/cif/account` | GET | CIF番号から口座情報取得 |
| `/accounts/info` | GET | 口座名義取得 |
| `/accounts/balance` | GET | 残高取得 |
| `/accounts/history` | GET | 入出金履歴取得 |
| `/transfer/internal` | POST | 行内振込 |
| `/transfer/external` | POST | 他行振込 |

### 11.2 環境変数一覧

| 変数名 | デフォルト値 | 説明 |
|-------|------------|------|
| `api.proc.base.url` | `http://localhost:9081/api-proc/api` | API-PROCのベースURL |
| `api.proc.connect.timeout` | `5000` | 接続タイムアウト（ミリ秒） |
| `api.proc.read.timeout` | `10000` | 読み取りタイムアウト（ミリ秒） |

### 11.3 ディレクトリ構成

```
api-exp/
├── src/
│   └── main/
│       ├── java/
│       │   └── jp/sample/
│       │       ├── rest/
│       │       ├── resource/
│       │       ├── service/
│       │       ├── client/
│       │       ├── dto/
│       │       └── exception/
│       └── liberty/
│           └── config/
│               └── server.xml
├── target/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── DESIGN.md
└── README.md
```

---

## 12. 変更履歴

| 日付 | バージョン | 変更内容 | 作成者 |
|-----|----------|---------|-------|
| 2026-02-16 | 1.0 | 初版作成 | - |

---

**以上**