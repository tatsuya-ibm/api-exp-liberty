# API-EXP テスト手順書

このドキュメントでは、API-EXPの各APIエンドポイントのテスト手順を説明します。

## 目次

1. [テスト環境の準備](#テスト環境の準備)
2. [口座情報取得APIのテスト](#口座情報取得apiのテスト)
3. [行内振込APIのテスト](#行内振込apiのテスト)
4. [他行振込APIのテスト](#他行振込apiのテスト)
5. [エラーケースのテスト](#エラーケースのテスト)

---

## テスト環境の準備

### 前提条件

- PostgreSQLが起動していること
- API-PROCが起動していること（http://localhost:9081）
- API-EXPが起動していること（http://localhost:9082）
- テストデータが投入されていること

### テストデータの確認

```bash
psql -U postgres -d bankdb

-- CIFデータ確認
SELECT * FROM cif_management;

-- 口座データ確認
SELECT * FROM account;

-- 入出金履歴確認
SELECT * FROM transaction_history ORDER BY transaction_at DESC LIMIT 10;
```

---

## 口座情報取得APIのテスト

### エンドポイント
```
GET /api-exp/api/account/info?cifNumber={cifNumber}
```

### テストケース1: 正常系

**リクエスト:**
```bash
curl -X GET "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890" -H "Accept: application/json"
```

**期待されるレスポンス（200 OK）:**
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
      "amount": 10000.00,
      "comment": "ATM出金"
    }
  ]
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが200
- ✅ 口座番号が上3桁マスキングされている（`***4567`形式）
- ✅ 入出金区別が「入金」「出金」で表示されている
- ✅ 金額が正の値で表示されている
- ✅ 直近30日分の履歴が取得されている

### テストケース2: 存在しないCIF番号

**リクエスト:**
```bash
curl -X GET "http://localhost:9082/api-exp/api/account/info?cifNumber=9999999999" -H "Accept: application/json"
```

**期待されるレスポンス（404 Not Found）:**
```json
{
  "errorCode": "0001",
  "errorMessage": "CIF番号が見つかりません"
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが404
- ✅ エラーコードが`0001`
- ✅ エラーメッセージが適切

### テストケース3: パラメータ不足

**リクエスト:**
```bash
curl -X GET "http://localhost:9082/api-exp/api/account/info" -H "Accept: application/json"
```

**期待されるレスポンス（400 Bad Request）:**
```json
{
  "errorCode": "0006",
  "errorMessage": "必須パラメータが不足しています"
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが400
- ✅ エラーコードが`0006`

---

## 行内振込APIのテスト

### エンドポイント
```
POST /api-exp/api/transfer/internal
```

### テストケース1: 正常系

**リクエスト:**
```bash
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -H "Accept: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"002\",\"destAccountNumber\":\"7654321\",\"amount\":10000}"
```

PowerShellの場合：
```powershell
$body = @{
    cifNumber = "1234567890"
    destBranchCode = "002"
    destAccountNumber = "7654321"
    amount = 10000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:9082/api-exp/api/transfer/internal" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body
```

**期待されるレスポンス（200 OK）:**
```json
{
  "status": 0
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが200
- ✅ ステータスが`0`（成功）
- ✅ データベースで振込元の残高が減少している
- ✅ データベースで振込先の残高が増加している
- ✅ 入出金履歴が記録されている

### テストケース2: 残高不足

**事前準備:**
```sql
-- 残高を少なくする
UPDATE account SET balance = 100 WHERE branch_code = '001' AND account_number = '1234567';
```

**リクエスト:**
```bash
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"002\",\"destAccountNumber\":\"7654321\",\"amount\":100000}"
```

**期待されるレスポンス（400 Bad Request）:**
```json
{
  "errorCode": "0005",
  "errorMessage": "振込処理に失敗しました"
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが400
- ✅ エラーコードが`0005`
- ✅ 残高が変更されていない

### テストケース3: 必須パラメータ不足

**リクエスト:**
```bash
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"002\"}"
```

**期待されるレスポンス（400 Bad Request）:**
```json
{
  "errorCode": "0006",
  "errorMessage": "宛先口座番号が指定されていません"
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが400
- ✅ エラーコードが`0006`

---

## 他行振込APIのテスト

### エンドポイント
```
POST /api-exp/api/transfer/external
```

### テストケース1: 正常系

**リクエスト:**
```bash
curl -X POST "http://localhost:9082/api-exp/api/transfer/external" ^
  -H "Content-Type: application/json" ^
  -H "Accept: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBankCode\":\"0005\",\"destBranchCode\":\"123\",\"destAccountNumber\":\"9876543\",\"amount\":50000}"
```

PowerShellの場合：
```powershell
$body = @{
    cifNumber = "1234567890"
    destBankCode = "0005"
    destBranchCode = "123"
    destAccountNumber = "9876543"
    amount = 50000
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:9082/api-exp/api/transfer/external" `
  -Method Post `
  -ContentType "application/json" `
  -Body $body
```

**期待されるレスポンス（200 OK）:**
```json
{
  "status": 0
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが200
- ✅ ステータスが`0`（成功）
- ✅ データベースで振込元の残高が減少している
- ✅ 振込トランザクションが記録されている

### テストケース2: 銀行コード不足

**リクエスト:**
```bash
curl -X POST "http://localhost:9082/api-exp/api/transfer/external" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"123\",\"destAccountNumber\":\"9876543\",\"amount\":50000}"
```

**期待されるレスポンス（400 Bad Request）:**
```json
{
  "errorCode": "0006",
  "errorMessage": "宛先銀行コードが指定されていません"
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが400
- ✅ エラーコードが`0006`

---

## エラーケースのテスト

### テストケース1: API-PROC停止時

**事前準備:**
```bash
# API-PROCを停止
cd C:\projects\mizu-api\api-proc
# Ctrl+C で停止
```

**リクエスト:**
```bash
curl -X GET "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890"
```

**期待されるレスポンス（503 Service Unavailable）:**
```json
{
  "errorCode": "0007",
  "errorMessage": "API-PROCとの通信に失敗しました"
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが503
- ✅ エラーコードが`0007`

**事後処理:**
```bash
# API-PROCを再起動
mvnw liberty:dev
```

### テストケース2: 不正なJSON形式

**リクエスト:**
```bash
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -d "{invalid json}"
```

**期待されるレスポンス（400 Bad Request）:**
```json
{
  "errorCode": "9999",
  "errorMessage": "システムエラーが発生しました"
}
```

**検証ポイント:**
- ✅ HTTPステータスコードが400または500
- ✅ エラーレスポンスが返却される

---

## テスト結果の記録

### テスト実行チェックリスト

| # | テストケース | 結果 | 備考 |
|---|------------|------|------|
| 1 | 口座情報取得 - 正常系 | ☐ | |
| 2 | 口座情報取得 - CIF不存在 | ☐ | |
| 3 | 口座情報取得 - パラメータ不足 | ☐ | |
| 4 | 行内振込 - 正常系 | ☐ | |
| 5 | 行内振込 - 残高不足 | ☐ | |
| 6 | 行内振込 - パラメータ不足 | ☐ | |
| 7 | 他行振込 - 正常系 | ☐ | |
| 8 | 他行振込 - パラメータ不足 | ☐ | |
| 9 | API-PROC停止時 | ☐ | |
| 10 | 不正なJSON | ☐ | |

---

## パフォーマンステスト

### 負荷テスト（オプション）

Apache Benchを使用した簡易負荷テスト：

```bash
# 100リクエスト、同時接続10
ab -n 100 -c 10 "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890"
```

**確認ポイント:**
- 平均レスポンスタイム
- エラー率
- スループット

---

## トラブルシューティング

### テストが失敗する場合

1. **ログを確認**
```bash
# API-EXPのログ
type target\liberty\wlp\usr\servers\defaultServer\logs\messages.log

# API-PROCのログ
cd ..\api-proc
type target\liberty\wlp\usr\servers\defaultServer\logs\messages.log
```

2. **データベースの状態を確認**
```sql
-- 残高確認
SELECT * FROM account WHERE branch_code = '001' AND account_number = '1234567';

-- 履歴確認
SELECT * FROM transaction_history ORDER BY transaction_at DESC LIMIT 5;
```

3. **ネットワーク接続を確認**
```bash
# API-PROCへの接続確認
curl http://localhost:9081/api-proc/api/

# API-EXPへの接続確認
curl http://localhost:9082/api-exp/api/
```

---

## 次のステップ

- [README.md](README.md) - プロジェクト概要
- [LOCAL_SETUP.md](LOCAL_SETUP.md) - ローカル実行手順
- [DESIGN.md](DESIGN.md) - 詳細設計書

---

Made with Bob