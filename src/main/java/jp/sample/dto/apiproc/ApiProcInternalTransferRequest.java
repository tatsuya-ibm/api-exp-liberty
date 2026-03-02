package jp.sample.dto.apiproc;

import jakarta.json.bind.annotation.JsonbProperty;
import java.math.BigDecimal;

/**
 * 行内振込リクエストDTO（API-PROC用）
 */
public class ApiProcInternalTransferRequest {
    @JsonbProperty("branchCode")
    private String branchCode;
    
    @JsonbProperty("accountNumber")
    private String accountNumber;
    
    @JsonbProperty("destBranchCode")
    private String destBranchCode;
    
    @JsonbProperty("destAccountNumber")
    private String destAccountNumber;
    
    @JsonbProperty("amount")
    private BigDecimal amount;
    
    public ApiProcInternalTransferRequest() {
    }
    
    public ApiProcInternalTransferRequest(String branchCode, String accountNumber,
                                         String destBranchCode, String destAccountNumber,
                                         BigDecimal amount) {
        this.branchCode = branchCode;
        this.accountNumber = accountNumber;
        this.destBranchCode = destBranchCode;
        this.destAccountNumber = destAccountNumber;
        this.amount = amount;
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
    
    public String getDestBranchCode() {
        return destBranchCode;
    }
    
    public void setDestBranchCode(String destBranchCode) {
        this.destBranchCode = destBranchCode;
    }
    
    public String getDestAccountNumber() {
        return destAccountNumber;
    }
    
    public void setDestAccountNumber(String destAccountNumber) {
        this.destAccountNumber = destAccountNumber;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}

// Made with Bob