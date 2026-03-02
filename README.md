# API-EXP - 銀行口座管理エクスペリエンス系API

## 概要

API-EXPは、銀行口座管理システムのエクスペリエンス系APIです。API-PROC（プロセス系API）と連携し、顧客向けの口座情報照会および振込機能を提供します。

## 技術スタック

- **Java**: 21
- **アプリケーションサーバー**: OpenLiberty
- **フレームワーク**: Jakarta EE 10
- **データ形式**: JSON
- **実行環境**: Docker / Windows ローカル
- **外部連携**: API-PROC（HTTPクライアント経由）

## プロジェクト構成

```
api-exp/
├── src/
│   └── main/
│       ├── java/
│       │   └── jp/sample/
│       │       ├── rest/           # REST Application
│       │       ├── resource/       # REST APIエンドポイント
│       │       ├── service/        # ビジネスロジック
│       │       ├── client/         # API-PROC連携
│       │       ├── dto/            # データ転送オブジェクト
│       │       └── exception/      # 例外クラス
│       └── liberty/
│           └── config/
│               └── server.xml      # OpenLiberty設定
├── docker-compose.yml      # Docker Compose設定
├── Dockerfile              # Dockerイメージ定義
├── pom.xml                 # Maven設定
├── DESIGN.md               # 設計書
├── IMPLEMENTATION_PLAN.md  # 実装計画書
└── LOCAL_SETUP.md          # ローカル実行手順書
```

## クイックスタート

### 前提条件

- Java 21
- Maven 3.8+
- Docker & Docker Compose （コンテナ実行の場合）
- API-PROCが利用可能であること

### Docker Composeで起動（推奨）

```bash
# 1. API-PROCのDockerイメージをビルド（まだの場合）
cd ../api-proc
mvnw clean package
docker build -t api-proc:1.0 .

# 2. API-EXPのビルド
cd ../api-exp
mvnw clean package

# 3. すべてのサービスを起動
docker-compose up -d

# 4. ログ確認
docker-compose logs -f api-exp

# 5. 動作確認
curl "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890"
```

### ローカル環境で起動

詳細な手順は [LOCAL_SETUP.md](LOCAL_SETUP.md) を参照してください。

```bash
# 1. API-PROCが起動していることを確認
# http://localhost:9081/api-proc/api が利用可能であること

# 2. ビルド
mvnw clean package

# 3. 開発モードで起動
mvnw liberty:dev
```

## API エンドポイント

### ベースURL
- ローカル: `http://localhost:9082/api-exp/api`
- Docker: `http://localhost:9082/api-exp/api`

### 口座情報

#### 口座情報取得
```
GET /account/info?cifNumber={cifNumber}
```

**レスポンス例:**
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
    }
  ]
}
```

### 振込

#### 行内振込
```
POST /transfer/internal
Content-Type: application/json

{
  "cifNumber": "1234567890",
  "destBranchCode": "002",
  "destAccountNumber": "7654321",
  "amount": 10000
}
```

**レスポンス例:**
```json
{
  "status": 0
}
```

#### 他行振込
```
POST /transfer/external
Content-Type: application/json

{
  "cifNumber": "1234567890",
  "destBankCode": "0005",
  "destBranchCode": "123",
  "destAccountNumber": "9876543",
  "amount": 50000
}
```

**レスポンス例:**
```json
{
  "status": 0
}
```

## エラーレスポンス

すべてのエラーは以下の形式で返されます：

```json
{
  "errorCode": "0001",
  "errorMessage": "エラーの詳細メッセージ"
}
```

### エラーコード一覧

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

## 開発

### ビルド
```bash
mvnw clean package
```

### 開発モード（ホットリロード）
```bash
mvnw liberty:dev
```

### Dockerイメージビルド
```bash
docker build -t api-exp:1.0 .
```

## 設定

### 環境変数

| 変数名 | デフォルト値 | 説明 |
|-------|------------|------|
| `api.proc.base.url` | `http://localhost:9081/api-proc/api` | API-PROCのベースURL |
| `api.proc.connect.timeout` | `5000` | 接続タイムアウト（ミリ秒） |
| `api.proc.read.timeout` | `10000` | 読み取りタイムアウト（ミリ秒） |

### ポート設定

| サービス | ポート | 説明 |
|---------|-------|------|
| API-EXP HTTP | 9082 | HTTPエンドポイント |
| API-EXP HTTPS | 9444 | HTTPSエンドポイント |
| API-PROC | 9081 | API-PROCのHTTPエンドポイント |
| PostgreSQL | 5432 | データベース |

## ドキュメント

- [DESIGN.md](DESIGN.md) - 詳細設計書
- [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md) - 実装計画書
- [LOCAL_SETUP.md](LOCAL_SETUP.md) - ローカル実行手順書

## トラブルシューティング

### API-PROCに接続できない

```bash
# API-PROCが起動しているか確認
curl http://localhost:9081/api-proc/api/

# Docker環境の場合、ネットワーク接続を確認
docker-compose ps
docker-compose logs api-proc
```

### ポートが既に使用されている

```bash
# Windowsでポート使用状況を確認
netstat -ano | findstr :9082

# 使用中のプロセスを終了するか、server.xmlでポートを変更
```

## ライセンス

このプロジェクトはサンプルプロジェクトです。

## 関連プロジェクト

- **API-PROC**: プロセス系API（データベースアクセス、業務処理）

---

Made with Bob