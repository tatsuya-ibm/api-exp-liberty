package jp.sample.dto.apiproc;

import jakarta.json.bind.annotation.JsonbProperty;

/**
 * CIF口座情報レスポンスDTO（API-PROC用）
 */
public class CifAccountResponse {
    @JsonbProperty("branchCode")
    private String branchCode;
    
    @JsonbProperty("accountNumber")
    private String accountNumber;
    
    public CifAccountResponse() {
    }
    
    public CifAccountResponse(String branchCode, String accountNumber) {
        this.branchCode = branchCode;
        this.accountNumber = accountNumber;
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
}

// Made with Bob