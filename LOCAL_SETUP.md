# API-EXP ローカル実行手順書

このドキュメントでは、API-EXPをWindowsローカル環境で実行する手順を説明します。

## 目次

1. [前提条件](#前提条件)
2. [環境構築](#環境構築)
3. [API-PROCの起動](#api-procの起動)
4. [API-EXPのビルドと起動](#api-expのビルドと起動)
5. [動作確認](#動作確認)
6. [トラブルシューティング](#トラブルシューティング)

---

## 前提条件

### 必須ソフトウェア

- **Java 21** (OpenJDK または Oracle JDK)
- **Maven 3.8+**
- **PostgreSQL 15+** (API-PROC用)
- **Git** (ソースコード取得用)

### 確認方法

```bash
# Java バージョン確認
java -version
# 出力例: openjdk version "21.0.1"

# Maven バージョン確認
mvn -version
# 出力例: Apache Maven 3.9.5

# PostgreSQL バージョン確認
psql --version
# 出力例: psql (PostgreSQL) 15.5
```

---

## 環境構築

### 1. PostgreSQLのセットアップ

#### データベース作成

```bash
# PostgreSQLに接続
psql -U postgres

# データベース作成
CREATE DATABASE bankdb;

# 接続確認
\c bankdb

# 終了
\q
```

#### マイグレーションスクリプトの実行

```bash
# API-PROCのマイグレーションスクリプトを実行
cd C:\projects\mizu-api\api-proc

psql -U postgres -d bankdb -f db/migration/01_create_cif_table.sql
psql -U postgres -d bankdb -f db/migration/02_alter_existing_tables.sql
psql -U postgres -d bankdb -f db/migration/03_insert_test_data.sql
```

#### テストデータの確認

```bash
psql -U postgres -d bankdb

# CIFデータ確認
SELECT * FROM cif_management;

# 口座データ確認
SELECT * FROM account;

# 終了
\q
```

---

## API-PROCの起動

API-EXPはAPI-PROCに依存しているため、先にAPI-PROCを起動する必要があります。

### 1. API-PROCのビルド

```bash
cd C:\projects\mizu-api\api-proc

# ビルド
mvnw clean package
```

### 2. 環境変数の設定

```bash
# Windows コマンドプロンプト
set DB_HOST=localhost
set DB_PORT=5432
set DB_NAME=bankdb
set DB_USER=postgres
set DB_PASSWORD=postgres
```

または、PowerShellの場合：

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_NAME="bankdb"
$env:DB_USER="postgres"
$env:DB_PASSWORD="postgres"
```

### 3. API-PROCの起動

```bash
# 開発モードで起動
mvnw liberty:dev
```

起動完了メッセージ：
```
[INFO] CWWKF0011I: The defaultServer server is ready to run a smarter planet.
```

### 4. API-PROCの動作確認

別のターミナルで以下を実行：

```bash
# ヘルスチェック
curl http://localhost:9081/api-proc/api/

# CIF情報取得テスト
curl "http://localhost:9081/api-proc/api/cif/account?cifNumber=1234567890"
```

期待されるレスポンス：
```json
{
  "branchCode": "001",
  "accountNumber": "1234567"
}
```

---

## API-EXPのビルドと起動

### 1. プロジェクトディレクトリに移動

```bash
cd C:\projects\mizu-api\api-exp
```

### 2. ビルド

```bash
# クリーンビルド
mvnw clean package
```

ビルド成功メッセージ：
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
```

### 3. 開発モードで起動

```bash
mvnw liberty:dev
```

起動完了メッセージ：
```
[INFO] CWWKF0011I: The defaultServer server is ready to run a smarter planet.
[INFO] CWWKM2015I: Match number: 1 is [16/02/26 13:49:XX] 00000001 com.ibm.ws.app.manager.AppMessageHelper
```

**注意**: API-PROCが起動していない場合、API-EXPは起動しますが、API呼び出し時にエラーが発生します。

---

## 動作確認

### 1. 口座情報取得API

```bash
# 正常系テスト
curl "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890"
```

期待されるレスポンス：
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

### 2. 行内振込API

```bash
# 正常系テスト
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"002\",\"destAccountNumber\":\"7654321\",\"amount\":10000}"
```

期待されるレスポンス：
```json
{
  "status": 0
}
```

### 3. 他行振込API

```bash
# 正常系テスト
curl -X POST "http://localhost:9082/api-exp/api/transfer/external" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBankCode\":\"0005\",\"destBranchCode\":\"123\",\"destAccountNumber\":\"9876543\",\"amount\":50000}"
```

期待されるレスポンス：
```json
{
  "status": 0
}
```

### 4. エラーケースのテスト

#### 存在しないCIF番号

```bash
curl "http://localhost:9082/api-exp/api/account/info?cifNumber=9999999999"
```

期待されるレスポンス（404 Not Found）：
```json
{
  "errorCode": "0001",
  "errorMessage": "CIF番号が見つかりません"
}
```

#### パラメータ不足

```bash
curl "http://localhost:9082/api-exp/api/account/info"
```

期待されるレスポンス（400 Bad Request）：
```json
{
  "errorCode": "0006",
  "errorMessage": "必須パラメータが不足しています"
}
```

---

## トラブルシューティング

### 問題1: ポートが既に使用されている

**エラーメッセージ:**
```
Address already in use: bind
```

**解決方法:**

```bash
# ポート使用状況を確認
netstat -ano | findstr :9082

# プロセスを終了
taskkill /PID <プロセスID> /F

# または、server.xmlでポートを変更
```

### 問題2: API-PROCに接続できない

**エラーメッセージ:**
```
errorCode: "0007"
errorMessage: "API-PROCとの通信に失敗しました"
```

**解決方法:**

1. API-PROCが起動しているか確認
```bash
curl http://localhost:9081/api-proc/api/
```

2. API-PROCのログを確認
```bash
cd C:\projects\mizu-api\api-proc
# ログファイルを確認
type target\liberty\wlp\usr\servers\defaultServer\logs\messages.log
```

3. ファイアウォール設定を確認

### 問題3: PostgreSQLに接続できない

**エラーメッセージ:**
```
Connection refused
```

**解決方法:**

1. PostgreSQLサービスが起動しているか確認
```bash
# Windowsサービスを確認
sc query postgresql-x64-15
```

2. PostgreSQLを起動
```bash
# サービスを開始
net start postgresql-x64-15
```

3. 接続テスト
```bash
psql -U postgres -d bankdb
```

### 問題4: ビルドエラー

**エラーメッセージ:**
```
[ERROR] Failed to execute goal
```

**解決方法:**

1. Mavenキャッシュをクリア
```bash
mvnw clean
rmdir /s /q %USERPROFILE%\.m2\repository
```

2. 再ビルド
```bash
mvnw clean package
```

### 問題5: Java バージョンエラー

**エラーメッセージ:**
```
Unsupported class file major version
```

**解決方法:**

1. Java バージョンを確認
```bash
java -version
```

2. Java 21をインストール
- [Adoptium](https://adoptium.net/)からJava 21をダウンロード
- 環境変数`JAVA_HOME`を設定

3. 確認
```bash
echo %JAVA_HOME%
java -version
```

---

## 開発時のTips

### ホットリロード

`mvnw liberty:dev`で起動すると、ソースコード変更時に自動的に再デプロイされます。

### ログレベルの変更

`src/main/liberty/config/server.xml`に以下を追加：

```xml
<logging traceSpecification="*=info:jp.sample.*=all" />
```

### デバッグモード

```bash
# デバッグポート5005で起動
mvnw liberty:dev -DdebugPort=5005
```

IDEから`localhost:5005`に接続してデバッグできます。

---

## 停止方法

### API-EXPの停止

開発モードで起動している場合：
- ターミナルで `Ctrl+C` を押す
- または `q` を入力してEnter

### API-PROCの停止

同様に `Ctrl+C` または `q` で停止

### PostgreSQLの停止

```bash
# サービスを停止
net stop postgresql-x64-15
```

---

## 次のステップ

- [README.md](README.md) - プロジェクト概要
- [DESIGN.md](DESIGN.md) - 詳細設計書
- [IMPLEMENTATION_PLAN.md](IMPLEMENTATION_PLAN.md) - 実装計画書

---

Made with Bob