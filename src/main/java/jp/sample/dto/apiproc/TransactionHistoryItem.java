package jp.sample.dto.apiproc;

import jakarta.json.bind.annotation.JsonbProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 入出金履歴項目DTO（API-PROC用）
 */
public class TransactionHistoryItem {
    @JsonbProperty("transactionDate")
    private LocalDateTime transactionDate;
    
    @JsonbProperty("amount")
    private BigDecimal amount;
    
    @JsonbProperty("comment")
    private String comment;
    
    public TransactionHistoryItem() {
    }
    
    public TransactionHistoryItem(LocalDateTime transactionDate, BigDecimal amount, String comment) {
        this.transactionDate = transactionDate;
        this.amount = amount;
        this.comment = comment;
    }
    
    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }
    
    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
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