package jp.sample.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 入出金履歴項目DTO
 */
public class TransactionItem {
    private LocalDateTime transactionDate;
    private String transactionType;  // "入金" or "出金"
    private BigDecimal amount;
    private String comment;
    
    public TransactionItem() {
    }
    
    public TransactionItem(LocalDateTime transactionDate, String transactionType, 
                          BigDecimal amount, String comment) {
        this.transactionDate = transactionDate;
        this.transactionType = transactionType;
        this.amount = amount;
        this.comment = comment;
    }
    
    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }
    
    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }
    
    public String getTransactionType() {
        return transactionType;
    }
    
    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getComment() {
        return comment;
    }
    
    public void setComment(String comment) {
        this.comment = comment;
    }
}

// Made with Bob