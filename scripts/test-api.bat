@echo off
echo ========================================
echo API-EXP Test Script
echo ========================================
echo.

echo [1] Account Info API - Success Case
curl -X GET "http://localhost:9082/api-exp/api/account/info?cifNumber=1234567890" -H "Accept: application/json"
echo.
echo.

echo [2] Account Info API - CIF Not Found
curl -X GET "http://localhost:9082/api-exp/api/account/info?cifNumber=9999999999" -H "Accept: application/json"
echo.
echo.

echo [3] Account Info API - Missing Parameter
curl -X GET "http://localhost:9082/api-exp/api/account/info" -H "Accept: application/json"
echo.
echo.

echo [4] Internal Transfer API - Success Case
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -H "Accept: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"002\",\"destAccountNumber\":\"3456789\",\"amount\":10000}"
echo.
echo.

echo [5] Internal Transfer API - Missing Parameter
curl -X POST "http://localhost:9082/api-exp/api/transfer/internal" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"002\"}"
echo.
echo.

echo [6] External Transfer API - Success Case
curl -X POST "http://localhost:9082/api-exp/api/transfer/external" ^
  -H "Content-Type: application/json" ^
  -H "Accept: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBankCode\":\"0001\",\"destBranchCode\":\"002\",\"destAccountNumber\":\"3456789\",\"amount\":50000}"
echo.
echo.

echo [7] External Transfer API - Missing Parameter
curl -X POST "http://localhost:9082/api-exp/api/transfer/external" ^
  -H "Content-Type: application/json" ^
  -d "{\"cifNumber\":\"1234567890\",\"destBranchCode\":\"123\",\"destAccountNumber\":\"9876543\",\"amount\":50000}"
echo.
echo.

echo ========================================
echo Test Completed
echo ========================================
pause
