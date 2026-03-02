package jp.sample.dto.apiproc;

import jakarta.json.bind.annotation.JsonbProperty;

/**
 * ステータスレスポンスDTO（API-PROC用）
 */
public class StatusResponse {
    @JsonbProperty("status")
    private Integer status;
    
    public StatusResponse() {
    }
    
    public StatusResponse(Integer status) {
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