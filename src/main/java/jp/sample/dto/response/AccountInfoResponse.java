package jp.sample.dto.response;

import java.math.BigDecimal;
import java.util.List;

/**
 * 口座情報レスポンスDTO
 */
public class AccountInfoResponse {
    private String accountName;
    private String branchCode;
    private String accountNumber;  // マスキング済み
    private BigDecimal balance;
    private List<TransactionItem> transactions;
    
    public AccountInfoResponse() {
    }
    
    public AccountInfoResponse(String accountName, String branchCode, String accountNumber,
                              BigDecimal balance, List<TransactionItem> transactions) {
        this.accountName = accountName;
        this.branchCode = branchCode;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.transactions = transactions;
    }
    
    public String getAccountName() {
        return accountName;
    }
    
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }
    
    public String getBranchCode() {
        return branchCode;
    }
    
    public void setBranchCode(String branchCode) {
        this.branchCode = branchCode;
    }
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    public List<TransactionItem> getTransactions() {
        return transactions;
    }
    
    public void setTransactions(List<TransactionItem> transactions) {
        this.transactions = transactions;
    }
}

// Made with Bob