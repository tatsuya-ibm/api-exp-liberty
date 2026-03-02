package jp.sample.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.sample.client.ApiProcClient;
import jp.sample.dto.apiproc.*;
import jp.sample.dto.response.AccountInfoResponse;
import jp.sample.dto.response.TransactionItem;
import jp.sample.exception.BusinessException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 口座情報サービス
 */
@ApplicationScoped
public class AccountService {
    
    @Inject
    private ApiProcClient apiProcClient;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    /**
     * 口座情報を取得
     * @param cifNumber CIF番号
     * @return 口座情報
     */
    public AccountInfoResponse getAccountInfo(String cifNumber) {
        // パラメータ検証
        if (cifNumber == null || cifNumber.isEmpty()) {
            throw new BusinessException(BusinessException.ERROR_MISSING_PARAMETER, 
                                      "必須パラメータが不足しています");
        }
        
        // 1. CIF番号から口座情報を取得
        CifAccountResponse cifAccount = apiProcClient.getCifAccount(cifNumber);
        String branchCode = cifAccount.getBranchCode();
        String accountNumber = cifAccount.getAccountNumber();
        
        // 2. 口座名義を取得
        AccountNameResponse accountName = apiProcClient.getAccountName(branchCode, accountNumber);
        
        // 3. 残高を取得
        BalanceResponse balance = apiProcClient.getBalance(branchCode, accountNumber);
        
        // 4. 入出金履歴を取得（直近30日分）
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);
        String startDateStr = startDate.format(DATE_FORMATTER);
        String endDateStr = endDate.format(DATE_FORMATTER);
        
        TransactionHistoryResponse history = apiProcClient.getHistory(
                branchCode, accountNumber, startDateStr, endDateStr);
        
        // 5. 口座番号をマスキング
        String maskedAccountNumber = maskAccountNumber(accountNumber);
        
        // 6. 入出金履歴を変換
        List<TransactionItem> transactions = convertTransactions(history.getHistories());
        
        // 7. レスポンスを作成
        return new AccountInfoResponse(
                accountName.getAccountName(),
                branchCode,
                maskedAccountNumber,
                balance.getBalance(),
                transactions
        );
    }
    
    /**
     * 口座番号をマスキング
     * @param accountNumber 口座番号（7桁）
     * @return マスキング済み口座番号（***4567形式）
     */
    private String maskAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() < 4) {
            return accountNumber;
        }
        return "***" + accountNumber.substring(3);
    }
    
    /**
     * 入出金履歴を変換
     * @param histories API-PROCの履歴
     * @return 変換後の履歴
     */
    private List<TransactionItem> convertTransactions(List<TransactionHistoryItem> histories) {
        if (histories == null) {
            return new ArrayList<>();
        }
        
        List<TransactionItem> transactions = new ArrayList<>();
        for (TransactionHistoryItem history : histories) {
            String transactionType = convertTransactionType(history.getAmount());
            BigDecimal amount = history.getAmount().abs();
            
            TransactionItem item = new TransactionItem(
                    history.getTransactionDate(),
                    transactionType,
                    amount,
                    history.getComment()
            );
            transactions.add(item);
        }
        
        return transactions;
    }
    
    /**
     * 入出金区別を変換
     * @param amount 金額
     * @return "入金" または "出金"
     */
    private String convertTransactionType(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) >= 0) {
            return "入金";
        } else {
            return "出金";
        }
    }
}

// Made with Bob