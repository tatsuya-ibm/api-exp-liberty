# API-EXP 実装計画書

## 1. 実装の全体フロー

### 1.1 実装順序

```mermaid
graph TD
    A[1. 基盤設定] --> B[2. DTO作成]
    B --> C[3. Exception作成]
    C --> D[4. Client層実装]
    D --> E[5. Service層実装]
    E --> F[6. Resource層実装]
    F --> G[7. 設定ファイル更新]
    G --> H[8. ドキュメント作成]
    H --> I[9. 動作確認]
```

### 1.2 実装ステップ詳細

#### ステップ1: 基盤設定
- [ ] `pom.xml`の依存関係追加
- [ ] `server.xml`の設定更新

#### ステップ2: DTO作成（15ファイル）
- [ ] リクエストDTO（2ファイル）
  - [ ] `InternalTransferRequest.java`
  - [ ] `ExternalTransferRequest.java`
- [ ] レスポンスDTO（4ファイル）
  - [ ] `AccountInfoResponse.java`
  - [ ] `TransactionItem.java`
  - [ ] `TransferResponse.java`
  - [ ] `ErrorResponse.java`
- [ ] API-PROC連携用DTO（9ファイル）
  - [ ] `CifAccountResponse.java`
  - [ ] `AccountNameResponse.java`
  - [ ] `BalanceResponse.java`
  - [ ] `TransactionHistoryResponse.java`
  - [ ] `TransactionHistoryItem.java`
  - [ ] `ApiProcInternalTransferRequest.java`
  - [ ] `ApiProcExternalTransferRequest.java`
  - [ ] `StatusResponse.java`
  - [ ] `ApiProcErrorResponse.java`

#### ステップ3: Exception作成（1ファイル）
- [ ] `BusinessException.java`

#### ステップ4: Client層実装（2ファイル）
- [ ] `ApiProcClient.java`（インターフェース）
- [ ] `ApiProcClientImpl.java`（実装クラス）

#### ステップ5: Service層実装（2ファイル）
- [ ] `AccountService.java`
- [ ] `TransferService.java`

#### ステップ6: Resource層実装（2ファイル）
- [ ] `AccountResource.java`
- [ ] `TransferResource.java`

#### ステップ7: 設定ファイル更新
- [ ] `server.xml`の最終調整
- [ ] `pom.xml`の最終確認

#### ステップ8: ドキュメント作成
- [ ] `README.md`（プロジェクト概要、起動手順）
- [ ] `LOCAL_SETUP.md`（ローカル実行手順書）
- [ ] `docker-compose.yml`（コンテナ起動設定）
- [ ] `Dockerfile`（コンテナイメージ定義）
- [ ] `.dockerignore`
- [ ] `API_TEST.md`（APIテスト手順書）

#### ステップ9: 動作確認
- [ ] ローカル環境での起動確認
- [ ] 各APIの動作確認
- [ ] エラーケースの確認

---

## 2. ファイル一覧と実装内容

### 2.1 DTO層（15ファイル）

#### リクエストDTO

**src/main/java/jp/sample/dto/request/InternalTransferRequest.java**
```java
package jp.sample.dto.request;

import java.math.BigDecimal;

public class InternalTransferRequest {
    private String cifNumber;
    private String destBranchCode;
    private String destAccountNumber;
    private BigDecimal amount;
    
    // Getters/Setters
}
```

**src/main/java/jp/sample/dto/request/ExternalTransferRequest.java**
```java
package jp.sample.dto.request;

import java.math.BigDecimal;

public class ExternalTransferRequest {
    private String cifNumber;
    private String destBankCode;
    private String destBranchCode;
    private String destAccountNumber;
    private BigDecimal amount;
    
    // Getters/Setters
}
```

#### レスポンスDTO

**src/main/java/jp/sample/dto/response/AccountInfoResponse.java**
```java
package jp.sample.dto.response;

import java.math.BigDecimal;
import java.util.List;

public class AccountInfoResponse {
    private String accountName;
    private String branchCode;
    private String accountNumber;  // マスキング済み
    private BigDecimal balance;
    private List<TransactionItem> transactions;
    
    // Getters/Setters
}
```

**src/main/java/jp/sample/dto/response/TransactionItem.java**
```java
package jp.sample.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionItem {
    private LocalDateTime transactionDate;
    private String transactionType;  // "入金" or "出金"
    private BigDecimal amount;
    private String comment;
    
    // Getters/Setters
}
```

**src/main/java/jp/sample/dto/response/TransferResponse.java**
```java
package jp.sample.dto.response;

public class TransferResponse {
    private Integer status;
    
    // Constructor, Getters/Setters
}
```

**src/main/java/jp/sample/dto/response/ErrorResponse.java**
```java
package jp.sample.dto.response;

public class ErrorResponse {
    private String errorCode;
    private String errorMessage;
    
    // Constructor, Getters/Setters
}
```

#### API-PROC連携用DTO（9ファイル）

これらはAPI-PROCのレスポンス/リクエスト形式に合わせたDTOです。

### 2.2 Exception層（1ファイル）

**src/main/java/jp/sample/exception/BusinessException.java**
```java
package jp.sample.exception;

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
    
    // Constructor, Getters
}
```

### 2.3 Client層（2ファイル）

**src/main/java/jp/sample/client/ApiProcClient.java**
```java
package jp.sample.client;

import jp.sample.dto.apiproc.*;

public interface ApiProcClient {
    CifAccountResponse getCifAccount(String cifNumber);
    AccountNameResponse getAccountName(String branchCode, String accountNumber);
    BalanceResponse getBalance(String branchCode, String accountNumber);
    TransactionHistoryResponse getHistory(String branchCode, String accountNumber, 
                                         String startDate, String endDate);
    StatusResponse internalTransfer(ApiProcInternalTransferRequest request);
    StatusResponse externalTransfer(ApiProcExternalTransferRequest request);
}
```

**src/main/java/jp/sample/client/ApiProcClientImpl.java**
- Jakarta REST Clientを使用
- `@ApplicationScoped`でCDI管理
- エラーハンドリング実装
- タイムアウト設定

### 2.4 Service層（2ファイル）

**src/main/java/jp/sample/service/AccountService.java**
```java
package jp.sample.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.sample.client.ApiProcClient;
import jp.sample.dto.response.AccountInfoResponse;

@ApplicationScoped
public class AccountService {
    @Inject
    private ApiProcClient apiProcClient;
    
    public AccountInfoResponse getAccountInfo(String cifNumber) {
        // 1. CIF番号から口座情報取得
        // 2. 口座名義取得
        // 3. 残高取得
        // 4. 入出金履歴取得（直近30日）
        // 5. データ統合・加工
        // 6. 口座番号マスキング
        // 7. 入出金区別変換
    }
    
    private String maskAccountNumber(String accountNumber) {
        // 上3桁を***でマスキング
    }
    
    private String convertTransactionType(BigDecimal amount) {
        // 正の値 → "入金"、負の値 → "出金"
    }
}
```

**src/main/java/jp/sample/service/TransferService.java**
```java
package jp.sample.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.sample.client.ApiProcClient;
import jp.sample.dto.request.*;
import jp.sample.dto.response.TransferResponse;

@ApplicationScoped
public class TransferService {
    @Inject
    private ApiProcClient apiProcClient;
    
    public TransferResponse internalTransfer(InternalTransferRequest request) {
        // 1. パラメータ検証
        // 2. CIF番号から振込元口座取得
        // 3. API-PROCの行内振込API呼び出し
        // 4. レスポンス返却
    }
    
    public TransferResponse externalTransfer(ExternalTransferRequest request) {
        // 1. パラメータ検証
        // 2. CIF番号から振込元口座取得
        // 3. API-PROCの他行振込API呼び出し
        // 4. レスポンス返却
    }
}
```

### 2.5 Resource層（2ファイル）

**src/main/java/jp/sample/resource/AccountResource.java**
```java
package jp.sample.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.sample.service.AccountService;

@Path("/account")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AccountResource {
    @Inject
    private AccountService accountService;
    
    @GET
    @Path("/info")
    public Response getAccountInfo(@QueryParam("cifNumber") String cifNumber) {
        // エラーハンドリング付きでサービス呼び出し
    }
}
```

**src/main/java/jp/sample/resource/TransferResource.java**
```java
package jp.sample.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.sample.service.TransferService;

@Path("/transfer")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TransferResource {
    @Inject
    private TransferService transferService;
    
    @POST
    @Path("/internal")
    public Response internalTransfer(InternalTransferRequest request) {
        // エラーハンドリング付きでサービス呼び出し
    }
    
    @POST
    @Path("/external")
    public Response externalTransfer(ExternalTransferRequest request) {
        // エラーハンドリング付きでサービス呼び出し
    }
}
```

---

## 3. 設定ファイル

### 3.1 pom.xml

追加する依存関係：
```xml
<!-- MicroProfile REST Client -->
<dependency>
    <groupId>org.eclipse.microprofile.rest.client</groupId>
    <artifactId>microprofile-rest-client-api</artifactId>
    <version>3.0</version>
    <scope>provided</scope>
</dependency>

<!-- JSON-B for JSON processing -->
<dependency>
    <groupId>jakarta.json.bind</groupId>
    <artifactId>jakarta.json.bind-api</artifactId>
    <version>3.0.0</version>
    <scope>provided</scope>
</dependency>
```

### 3.2 server.xml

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

---

## 4. ドキュメント・スクリプト

### 4.1 README.md
- プロジェクト概要
- クイックスタート
- API一覧
- 開発手順

### 4.2 LOCAL_SETUP.md
- 前提条件
- API-PROCの起動手順
- API-EXPのビルド・起動手順
- 動作確認手順
- トラブルシューティング

### 4.3 docker-compose.yml
```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: bankdb
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data
      - ../api-proc/db/migration:/docker-entrypoint-initdb.d
    networks:
      - bank-network

  api-proc:
    image: api-proc:1.0
    ports:
      - "9081:9081"
    environment:
      - DB_HOST=postgres
      - DB_PORT=5432
      - DB_NAME=bankdb
      - DB_USER=postgres
      - DB_PASSWORD=postgres
    depends_on:
      - postgres
    networks:
      - bank-network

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

volumes:
  postgres-data:

networks:
  bank-network:
    driver: bridge
```

### 4.4 Dockerfile
```dockerfile
FROM icr.io/appcafe/open-liberty:full-java21-openj9-ubi

COPY --chown=1001:0 target/api-exp.war /config/apps/
COPY --chown=1001:0 src/main/liberty/config/server.xml /config/

RUN configure.sh
```

### 4.5 .dockerignore
```
target/
.git/
.gitignore
*.md
.mvn/
mvnw
mvnw.cmd
```

### 4.6 API_TEST.md
- 各APIのテスト手順
- curlコマンド例
- 期待レスポンス
- エラーケースのテスト

---

## 5. 実装時の注意点

### 5.1 エラーハンドリング
- すべてのResource層でtry-catchを実装
- BusinessExceptionを適切なHTTPステータスに変換
- API-PROC呼び出し時の接続エラーを適切に処理

### 5.2 データ変換
- 口座番号マスキング：`accountNumber.substring(0, 3)`を`***`に置換
- 入出金区別：amountの正負で判定
- 日付範囲：`LocalDate.now().minusDays(30)`で計算

### 5.3 Jakarta REST Client
- `@RegisterRestClient`アノテーションを使用
- タイムアウト設定を適切に行う
- エラーレスポンスのハンドリング

### 5.4 CDI
- Service層は`@ApplicationScoped`
- Client実装も`@ApplicationScoped`
- `@Inject`で依存性注入

---

## 6. テスト計画

### 6.1 単体テスト（実装しない）
設計方針により、テストコードは作成しません。

### 6.2 手動テスト
1. **口座情報取得API**
   - 正常系：CIF番号1234567890で取得
   - 異常系：存在しないCIF番号
   - 異常系：パラメータ不足

2. **行内振込API**
   - 正常系：正常な振込
   - 異常系：残高不足
   - 異常系：存在しない宛先口座

3. **他行振込API**
   - 正常系：正常な振込
   - 異常系：残高不足
   - 異常系：パラメータ不足

---

## 7. 実装スケジュール

| ステップ | 作業内容 | 推定時間 |
|---------|---------|---------|
| 1 | 基盤設定 | 10分 |
| 2 | DTO作成（15ファイル） | 30分 |
| 3 | Exception作成 | 5分 |
| 4 | Client層実装 | 20分 |
| 5 | Service層実装 | 30分 |
| 6 | Resource層実装 | 20分 |
| 7 | 設定ファイル更新 | 10分 |
| 8 | ドキュメント作成 | 30分 |
| 9 | 動作確認 | 30分 |
| **合計** | | **約3時間** |

---

## 8. 次のアクション

1. この実装計画をユーザーに確認
2. 承認後、Codeモードに切り替え
3. 実装計画に従って順次実装
4. 各ステップ完了後、動作確認

---

**以上**