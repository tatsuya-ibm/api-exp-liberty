package jp.sample.client;

import jp.sample.dto.apiproc.*;

/**
 * API-PROCクライアントインターフェース
 */
public interface ApiProcClient {
    
    /**
     * CIF番号から口座情報を取得
     * @param cifNumber CIF番号
     * @return 口座情報
     */
    CifAccountResponse getCifAccount(String cifNumber);
    
    /**
     * 口座名義を取得
     * @param branchCode 支店番号
     * @param accountNumber 口座番号
     * @return 口座名義
     */
    AccountNameResponse getAccountName(String branchCode, String accountNumber);
    
    /**
     * 残高を取得
     * @param branchCode 支店番号
     * @param accountNumber 口座番号
     * @return 残高
     */
    BalanceResponse getBalance(String branchCode, String accountNumber);
    
    /**
     * 入出金履歴を取得
     * @param branchCode 支店番号
     * @param accountNumber 口座番号
     * @param startDate 開始日（yyyy-MM-dd）
     * @param endDate 終了日（yyyy-MM-dd）
     * @return 入出金履歴
     */
    TransactionHistoryResponse getHistory(String branchCode, String accountNumber, 
                                         String startDate, String endDate);
    
    /**
     * 行内振込
     * @param request 振込リクエスト
     * @return ステータス
     */
    StatusResponse internalTransfer(ApiProcInternalTransferRequest request);
    
    /**
     * 他行振込
     * @param request 振込リクエスト
     * @return ステータス
     */
    StatusResponse externalTransfer(ApiProcExternalTransferRequest request);
}

// Made with Bob