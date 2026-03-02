# API-EXP クイックスタートガイド

API-PROCが起動済み（ポート9081）の環境で、API-EXPをローカル起動してテストする手順です。

## 前提条件

✅ Java 21がインストール済み  
✅ Maven 3.8+がインストール済み  
✅ API-PROCが http://localhost:9081 で起動済み  
✅ PostgreSQLが起動済みでテストデータが投入済み

---

## 1. API-EXPのローカル起動

### ステップ1: プロジェクトディレクトリに移動

```bash
cd C:\projects\mizu-api\api-exp
```

### ステップ2: ビルド

```bash
mvnw clean package
```

**期待される出力:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
```

### ステップ3: 開発モードで起動

```bash
mvnw liberty:dev
```

**起動完了メッセージ:**
```
[INFO] CWWKF0011I: The defaultServer server is ready to run a smarter planet.
```

**起動ポート:** http://localhost:9082

---

## 2. 動作確認（簡易テスト）

### API-PROCの接続確認

```bash
curl http://localhost:9081/api-proc/api/
```

### API-EXPの接続確認

```bash
curl http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890
```

---

## 3. テストスクリプト

### Windows コマンドプロンプト用

以下の内容を `test-api.bat` として保存：

```batch
@echo off
echo ========================================
echo API-EXP テストスクリプト
echo ========================================
echo.

echo [1] 口座情報取得API - 正常系
curl -X GET "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890" -H "Accept: application/json"
echo.
echo.

echo [2] 口座情報取得API - CIF不存在
curl -X GET "http://localhost:9082/api-exp/api/account/info?cifNumber=9999999999" -H "Accept: application/json"
echo.
echo.

echo [3] 口座情報取得API - パラメータ不足
curl -X GET "http://localhost:9082/api-exp/api/account/info" -H "Accept: application/json"
echo.
echo.

echo [4] 行内振込API - 正常系
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -H "Accept: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"002\",\"destAccountNumber\":\"7654321\",\"amount\":10000}"
echo.
echo.

echo [5] 行内振込API - パラメータ不足
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"002\"}"
echo.
echo.

echo [6] 他行振込API - 正常系
curl -X POST "http://localhost:9082/api-exp/api/transfer/external" ^
  -H "Content-Type: application/json" ^
  -H "Accept: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBankCode\":\"0005\",\"destBranchCode\":\"123\",\"destAccountNumber\":\"9876543\",\"amount\":50000}"
echo.
echo.

echo [7] 他行振込API - パラメータ不足
curl -X POST "http://localhost:9082/api-exp/api/transfer/external" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"123\",\"destAccountNumber\":\"9876543\",\"amount\":50000}"
echo.
echo.

echo ========================================
echo テスト完了
echo ========================================
pause
```

### PowerShell用

以下の内容を `test-api.ps1` として保存：

```powershell
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "API-EXP テストスクリプト" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# テスト1: 口座情報取得 - 正常系
Write-Host "[1] 口座情報取得API - 正常系" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890" -Method Get
    $response | ConvertTo-Json -Depth 10
    Write-Host "✅ 成功" -ForegroundColor Green
} catch {
    Write-Host "❌ 失敗: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# テスト2: 口座情報取得 - CIF不存在
Write-Host "[2] 口座情報取得API - CIF不存在" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:9082/api-exp/api/account/info?cifNumber=9999999999" -Method Get
    $response | ConvertTo-Json
} catch {
    Write-Host "期待されるエラー: $($_.Exception.Response.StatusCode)" -ForegroundColor Yellow
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.ReadToEnd()
}
Write-Host ""

# テスト3: 口座情報取得 - パラメータ不足
Write-Host "[3] 口座情報取得API - パラメータ不足" -ForegroundColor Yellow
try {
    $response = Invoke-RestMethod -Uri "http://localhost:9082/api-exp/api/account/info" -Method Get
} catch {
    Write-Host "期待されるエラー: $($_.Exception.Response.StatusCode)" -ForegroundColor Yellow
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.ReadToEnd()
}
Write-Host ""

# テスト4: 行内振込 - 正常系
Write-Host "[4] 行内振込API - 正常系" -ForegroundColor Yellow
try {
    $body = @{
        cifNumber = "1234567890"
        destBranchCode = "002"
        destAccountNumber = "7654321"
        amount = 10000
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:9082/api-exp/api/transfer/internal" `
        -Method Post `
        -ContentType "application/json" `
        -Body $body
    $response | ConvertTo-Json
    Write-Host "✅ 成功" -ForegroundColor Green
} catch {
    Write-Host "❌ 失敗: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# テスト5: 行内振込 - パラメータ不足
Write-Host "[5] 行内振込API - パラメータ不足" -ForegroundColor Yellow
try {
    $body = @{
        cifNumber = "1234567890"
        destBranchCode = "002"
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:9082/api-exp/api/transfer/internal" `
        -Method Post `
        -ContentType "application/json" `
        -Body $body
} catch {
    Write-Host "期待されるエラー: $($_.Exception.Response.StatusCode)" -ForegroundColor Yellow
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.ReadToEnd()
}
Write-Host ""

# テスト6: 他行振込 - 正常系
Write-Host "[6] 他行振込API - 正常系" -ForegroundColor Yellow
try {
    $body = @{
        cifNumber = "1234567890"
        destBankCode = "0005"
        destBranchCode = "123"
        destAccountNumber = "9876543"
        amount = 50000
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:9082/api-exp/api/transfer/external" `
        -Method Post `
        -ContentType "application/json" `
        -Body $body
    $response | ConvertTo-Json
    Write-Host "✅ 成功" -ForegroundColor Green
} catch {
    Write-Host "❌ 失敗: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# テスト7: 他行振込 - パラメータ不足
Write-Host "[7] 他行振込API - パラメータ不足" -ForegroundColor Yellow
try {
    $body = @{
        cifNumber = "1234567890"
        destBranchCode = "123"
        destAccountNumber = "9876543"
        amount = 50000
    } | ConvertTo-Json

    $response = Invoke-RestMethod -Uri "http://localhost:9082/api-exp/api/transfer/external" `
        -Method Post `
        -ContentType "application/json" `
        -Body $body
} catch {
    Write-Host "期待されるエラー: $($_.Exception.Response.StatusCode)" -ForegroundColor Yellow
    $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
    $reader.BaseStream.Position = 0
    $reader.ReadToEnd()
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "テスト完了" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
```

---

## 4. テストスクリプトの実行方法

### コマンドプロンプトの場合

```bash
# スクリプトを実行
test-api.bat
```

### PowerShellの場合

```powershell
# 実行ポリシーを一時的に変更（初回のみ）
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope Process

# スクリプトを実行
.\test-api.ps1
```

---

## 5. 個別テストコマンド

### 口座情報取得

```bash
# 正常系
curl "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890"

# CIF不存在
curl "http://localhost:9082/api-exp/api/account/info?cifNumber=9999999999"
```

### 行内振込

```bash
# 正常系
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"002\",\"destAccountNumber\":\"7654321\",\"amount\":10000}"
```

### 他行振込

```bash
# 正常系
curl -X POST "http://localhost:9082/api-exp/api/transfer/external" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBankCode\":\"0005\",\"destBranchCode\":\"123\",\"destAccountNumber\":\"9876543\",\"amount\":50000}"
```

---

## 6. 期待されるレスポンス

### 口座情報取得 - 正常系（200 OK）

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

### 振込 - 正常系（200 OK）

```json
{
  "status": 0
}
```

### エラーレスポンス例（404 Not Found）

```json
{
  "errorCode": "0001",
  "errorMessage": "CIF番号が見つかりません"
}
```

---

## 7. トラブルシューティング

### API-EXPが起動しない

```bash
# ポート使用状況を確認
netstat -ano | findstr :9082

# 使用中の場合、プロセスを終了
taskkill /PID <プロセスID> /F
```

### API-PROCに接続できない

```bash
# API-PROCの起動確認
curl http://localhost:9081/api-proc/api/

# API-PROCのログ確認
cd ..\api-proc
type target\liberty\wlp\usr\servers\defaultServer\logs\messages.log
```

### テストが失敗する

```bash
# API-EXPのログ確認
type target\liberty\wlp\usr\servers\defaultServer\logs\messages.log

# データベースの状態確認
psql -U postgres -d bankdb
SELECT * FROM account WHERE branch_code = '001' AND account_number = '1234567';
```

---

## 8. 停止方法

### API-EXPの停止

開発モードで起動している場合：
- ターミナルで `Ctrl+C` を押す
- または `q` を入力してEnter

---

## 関連ドキュメント

- [LOCAL_SETUP.md](LOCAL_SETUP.md) - 詳細なローカル実行手順
- [API_TEST.md](API_TEST.md) - 包括的なテスト手順書
- [README.md](README.md) - プロジェクト概要

---

Made with Bob