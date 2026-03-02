package jp.sample.dto.request;

import java.math.BigDecimal;

/**
 * 行内振込リクエストDTO
 */
public class InternalTransferRequest {
    private String cifNumber;
    private String destBranchCode;
    private String destAccountNumber;
    private BigDecimal amount;
    
    public InternalTransferRequest() {
    }
    
    public String getCifNumber() {
        return cifNumber;
    }
    
    public void setCifNumber(String cifNumber) {
        this.cifNumber = cifNumber;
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