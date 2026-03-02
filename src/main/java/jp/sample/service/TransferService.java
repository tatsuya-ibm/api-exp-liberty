package jp.sample.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.sample.client.ApiProcClient;
import jp.sample.dto.apiproc.*;
import jp.sample.dto.request.ExternalTransferRequest;
import jp.sample.dto.request.InternalTransferRequest;
import jp.sample.dto.response.TransferResponse;
import jp.sample.exception.BusinessException;

/**
 * 振込サービス
 */
@ApplicationScoped
public class TransferService {
    
    @Inject
    private ApiProcClient apiProcClient;
    
    /**
     * 行内振込
     * @param request 振込リクエスト
     * @return 振込レスポンス
     */
    public TransferResponse internalTransfer(InternalTransferRequest request) {
        // パラメータ検証
        validateInternalTransferRequest(request);
        
        // CIF番号から振込元口座を取得
        CifAccountResponse cifAccount = apiProcClient.getCifAccount(request.getCifNumber());
        
        // API-PROC用のリクエストを作成
        ApiProcInternalTransferRequest apiProcRequest = new ApiProcInternalTransferRequest(
                cifAccount.getBranchCode(),
                cifAccount.getAccountNumber(),
                request.getDestBranchCode(),
                request.getDestAccountNumber(),
                request.getAmount()
        );
        
        // API-PROCの行内振込APIを呼び出し
        StatusResponse statusResponse = apiProcClient.internalTransfer(apiProcRequest);
        
        // レスポンスを返却
        return new TransferResponse(statusResponse.getStatus());
    }
    
    /**
     * 他行振込
     * @param request 振込リクエスト
     * @return 振込レスポンス
     */
    public TransferResponse externalTransfer(ExternalTransferRequest request) {
        // パラメータ検証
        validateExternalTransferRequest(request);
        
        // CIF番号から振込元口座を取得
        CifAccountResponse cifAccount = apiProcClient.getCifAccount(request.getCifNumber());
        
        // API-PROC用のリクエストを作成
        ApiProcExternalTransferRequest apiProcRequest = new ApiProcExternalTransferRequest(
                cifAccount.getBranchCode(),
                cifAccount.getAccountNumber(),
                request.getDestBankCode(),
                request.getDestBranchCode(),
                request.getDestAccountNumber(),
                request.getAmount()
        );
        
        // API-PROCの他行振込APIを呼び出し
        StatusResponse statusResponse = apiProcClient.externalTransfer(apiProcRequest);
        
        // レスポンスを返却
        return new TransferResponse(statusResponse.getStatus());
    }
    
    /**
     * 行内振込リクエストの検証
     * @param request リクエスト
     */
    private void validateInternalTransferRequest(InternalTransferRequest request) {
        if (request == null) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "必須パラメータが不足しています");
        }
        
        if (request.getCifNumber() == null || request.getCifNumber().isEmpty()) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "CIF番号が指定されていません");
        }
        
        if (request.getDestBranchCode() == null || request.getDestBranchCode().isEmpty()) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "宛先支店番号が指定されていません");
        }
        
        if (request.getDestAccountNumber() == null || request.getDestAccountNumber().isEmpty()) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "宛先口座番号が指定されていません");
        }
        
        if (request.getAmount() == null || request.getAmount().signum() <= 0) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "振込金額が不正です");
        }
    }
    
    /**
     * 他行振込リクエストの検証
     * @param request リクエスト
     */
    private void validateExternalTransferRequest(ExternalTransferRequest request) {
        if (request == null) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "必須パラメータが不足しています");
        }
        
        if (request.getCifNumber() == null || request.getCifNumber().isEmpty()) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "CIF番号が指定されていません");
        }
        
        if (request.getDestBankCode() == null || request.getDestBankCode().isEmpty()) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "宛先銀行コードが指定されていません");
        }
        
        if (request.getDestBranchCode() == null || request.getDestBranchCode().isEmpty()) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "宛先支店番号が指定されていません");
        }
        
        if (request.getDestAccountNumber() == null || request.getDestAccountNumber().isEmpty()) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "宛先口座番号が指定されていません");
        }
        
        if (request.getAmount() == null || request.getAmount().signum() <= 0) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "振込金額が不正です");
        }
    }
}

// Made with Bob