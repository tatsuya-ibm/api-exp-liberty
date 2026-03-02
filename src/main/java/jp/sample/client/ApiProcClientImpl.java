package jp.sample.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.sample.dto.apiproc.*;
import jp.sample.exception.BusinessException;

import java.util.concurrent.TimeUnit;

/**
 * API-PROCクライアント実装
 */
@ApplicationScoped
public class ApiProcClientImpl implements ApiProcClient {
    
    private static final String API_PROC_BASE_URL = System.getProperty("api.proc.base.url",
                                                    "http://localhost:9081/api-proc/api");
    private static final long CONNECT_TIMEOUT = Long.parseLong(
                                                System.getProperty("api.proc.connect.timeout", "5000"));
    private static final long READ_TIMEOUT = Long.parseLong(
                                                System.getProperty("api.proc.read.timeout", "10000"));
    
    private final Client client;
    
    public ApiProcClientImpl() {
        this.client = ClientBuilder.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT, TimeUnit.MILLISECONDS)
                .readTimeout(READ_TIMEOUT, TimeUnit.MILLISECONDS)
                .build();
    }
    
    @Override
    public CifAccountResponse getCifAccount(String cifNumber) {
        try {
            WebTarget target = client.target(API_PROC_BASE_URL)
                    .path("/cif/account")
                    .queryParam("cifNumber", cifNumber);
            
            System.out.println("=== Get CIF Account Request ===");
            System.out.println("URL: " + target.getUri());
            
            Response response = target.request(MediaType.APPLICATION_JSON).get();
            
            System.out.println("Response Status: " + response.getStatus());
            String responseBody = response.readEntity(String.class);
            System.out.println("Response Body: " + responseBody);
            System.out.println("===============================");
            
            if (response.getStatus() == 200) {
                // レスポンスを再パース
                return parseJson(responseBody, CifAccountResponse.class);
            } else if (response.getStatus() == 404) {
                throw new BusinessException(BusinessException.ERROR_CIF_NOT_FOUND,
                                          "CIF番号が見つかりません");
            } else {
                throw new BusinessException(BusinessException.ERROR_API_PROC_CONNECTION,
                                          "API-PROCとの通信に失敗しました");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(BusinessException.ERROR_API_PROC_CONNECTION,
                                      "API-PROCとの通信に失敗しました", e);
        }
    }
    
    private <T> T parseJson(String json, Class<T> clazz) {
        try {
            jakarta.json.bind.Jsonb jsonb = jakarta.json.bind.JsonbBuilder.create();
            return jsonb.fromJson(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("JSON parse error: " + json, e);
        }
    }
    
    @Override
    public AccountNameResponse getAccountName(String branchCode, String accountNumber) {
        try {
            WebTarget target = client.target(API_PROC_BASE_URL)
                    .path("/accounts/info")
                    .queryParam("branchCode", branchCode)
                    .queryParam("accountNumber", accountNumber);
            
            System.out.println("=== Get Account Name Request ===");
            System.out.println("URL: " + target.getUri());
            
            Response response = target.request(MediaType.APPLICATION_JSON).get();
            
            System.out.println("Response Status: " + response.getStatus());
            String responseBody = response.readEntity(String.class);
            System.out.println("Response Body: " + responseBody);
            System.out.println("================================");
            
            if (response.getStatus() == 200) {
                return parseJson(responseBody, AccountNameResponse.class);
            } else if (response.getStatus() == 404) {
                throw new BusinessException(BusinessException.ERROR_ACCOUNT_NOT_FOUND,
                                          "口座情報の取得に失敗しました");
            } else {
                throw new BusinessException(BusinessException.ERROR_API_PROC_CONNECTION,
                                          "API-PROCとの通信に失敗しました");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(BusinessException.ERROR_API_PROC_CONNECTION,
                                      "API-PROCとの通信に失敗しました", e);
        }
    }
    
    @Override
    public BalanceResponse getBalance(String branchCode, String accountNumber) {
        try {
            WebTarget target = client.target(API_PROC_BASE_URL)
                    .path("/accounts/balance")
                    .queryParam("branchCode", branchCode)
                    .queryParam("accountNumber", accountNumber);
            
            System.out.println("=== Get Balance Request ===");
            System.out.println("URL: " + target.getUri());
            
            Response response = target.request(MediaType.APPLICATION_JSON).get();
            
            System.out.println("Response Status: " + response.getStatus());
            String responseBody = response.readEntity(String.class);
            System.out.println("Response Body: " + responseBody);
            System.out.println("===========================");
            
            if (response.getStatus() == 200) {
                return parseJson(responseBody, BalanceResponse.class);
            } else {
                throw new BusinessException(BusinessException.ERROR_BALANCE_FAILED,
                                          "残高情報の取得に失敗しました");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(BusinessException.ERROR_BALANCE_FAILED,
                                      "残高情報の取得に失敗しました", e);
        }
    }
    
    @Override
    public TransactionHistoryResponse getHistory(String branchCode, String accountNumber,
                                                 String startDate, String endDate) {
        try {
            WebTarget target = client.target(API_PROC_BASE_URL)
                    .path("/accounts/history")
                    .queryParam("branchCode", branchCode)
                    .queryParam("accountNumber", accountNumber)
                    .queryParam("startDate", startDate)
                    .queryParam("endDate", endDate);
            
            System.out.println("=== Get History Request ===");
            System.out.println("URL: " + target.getUri());
            
            Response response = target.request(MediaType.APPLICATION_JSON).get();
            
            System.out.println("Response Status: " + response.getStatus());
            String responseBody = response.readEntity(String.class);
            System.out.println("Response Body: " + responseBody);
            System.out.println("===========================");
            
            if (response.getStatus() == 200) {
                return parseJson(responseBody, TransactionHistoryResponse.class);
            } else if (response.getStatus() == 404) {
                // 履歴が存在しない場合は空のリストを返す
                System.out.println("No history found, returning empty list");
                TransactionHistoryResponse emptyResponse = new TransactionHistoryResponse();
                emptyResponse.setHistories(new java.util.ArrayList<>());
                return emptyResponse;
            } else {
                throw new BusinessException(BusinessException.ERROR_HISTORY_FAILED,
                                          "入出金履歴の取得に失敗しました");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(BusinessException.ERROR_HISTORY_FAILED,
                                      "入出金履歴の取得に失敗しました", e);
        }
    }
    
    @Override
    public StatusResponse internalTransfer(ApiProcInternalTransferRequest request) {
        try {
            WebTarget target = client.target(API_PROC_BASE_URL)
                    .path("/transfer/internal");
            
            System.out.println("=== Internal Transfer Request ===");
            System.out.println("URL: " + target.getUri());
            System.out.println("branchCode: " + request.getBranchCode());
            System.out.println("accountNumber: " + request.getAccountNumber());
            System.out.println("destBranchCode: " + request.getDestBranchCode());
            System.out.println("destAccountNumber: " + request.getDestAccountNumber());
            System.out.println("amount: " + request.getAmount());
            
            Response response = target.request(MediaType.APPLICATION_JSON)
                    .post(Entity.json(request));
            
            System.out.println("Response Status: " + response.getStatus());
            String responseBody = response.readEntity(String.class);
            System.out.println("Response Body: " + responseBody);
            System.out.println("=================================");
            
            if (response.getStatus() == 200) {
                return parseJson(responseBody, StatusResponse.class);
            } else {
                throw new BusinessException(BusinessException.ERROR_TRANSFER_FAILED,
                                          "振込処理に失敗しました");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(BusinessException.ERROR_TRANSFER_FAILED,
                                      "振込処理に失敗しました", e);
        }
    }
    
    @Override
    public StatusResponse externalTransfer(ApiProcExternalTransferRequest request) {
        try {
            WebTarget target = client.target(API_PROC_BASE_URL)
                    .path("/transfer/external");
            
            System.out.println("=== External Transfer Request ===");
            System.out.println("URL: " + target.getUri());
            System.out.println("branchCode: " + request.getBranchCode());
            System.out.println("accountNumber: " + request.getAccountNumber());
            System.out.println("destBankCode: " + request.getDestBankCode());
            System.out.println("destBranchCode: " + request.getDestBranchCode());
            System.out.println("destAccountNumber: " + request.getDestAccountNumber());
            System.out.println("amount: " + request.getAmount());
            
            Response response = target.request(MediaType.APPLICATION_JSON)
                    .post(Entity.json(request));
            
            System.out.println("Response Status: " + response.getStatus());
            String responseBody = response.readEntity(String.class);
            System.out.println("Response Body: " + responseBody);
            System.out.println("=================================");
            
            if (response.getStatus() == 200) {
                return parseJson(responseBody, StatusResponse.class);
            } else {
                throw new BusinessException(BusinessException.ERROR_TRANSFER_FAILED,
                                          "振込処理に失敗しました");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(BusinessException.ERROR_TRANSFER_FAILED,
                                      "振込処理に失敗しました", e);
        }
    }
}

// Made with Bob