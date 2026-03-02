package jp.sample.dto.request;

import java.math.BigDecimal;

/**
 * 他行振込リクエストDTO
 */
public class ExternalTransferRequest {
    private String cifNumber;
    private String destBankCode;
    private String destBranchCode;
    private String destAccountNumber;
    private BigDecimal amount;
    
    public ExternalTransferRequest() {
    }
    
    public String getCifNumber() {
        return cifNumber;
    }
    
    public void setCifNumber(String cifNumber) {
        this.cifNumber = cifNumber;
    }
    
    public String getDestBankCode() {
        return destBankCode;
    }
    
    public void setDestBankCode(String destBankCode) {
        this.destBankCode = destBankCode;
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