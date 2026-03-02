package jp.sample.dto.response;

/**
 * 振込レスポンスDTO
 */
public class TransferResponse {
    private Integer status;
    
    public TransferResponse() {
    }
    
    public TransferResponse(Integer status) {
        this.status = status;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
}

// Made with Bob