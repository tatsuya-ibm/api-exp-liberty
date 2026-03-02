package jp.sample.dto.apiproc;

import jakarta.json.bind.annotation.JsonbProperty;
import java.math.BigDecimal;

/**
 * 残高レスポンスDTO（API-PROC用）
 */
public class BalanceResponse {
    @JsonbProperty("balance")
    private BigDecimal balance;
    
    public BalanceResponse() {
    }
    
    public BalanceResponse(BigDecimal balance) {
        this.balance = balance;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}

// Made with Bob