package jp.sample.dto.apiproc;

import jakarta.json.bind.annotation.JsonbProperty;

/**
 * 口座名義レスポンスDTO（API-PROC用）
 */
public class AccountNameResponse {
    @JsonbProperty("accountName")
    private String accountName;
    
    public AccountNameResponse() {
    }
    
    public AccountNameResponse(String accountName) {
        this.accountName = accountName;
    }
    
    public String getAccountName() {
        return accountName;
    }
    
    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }
}

// Made with Bob