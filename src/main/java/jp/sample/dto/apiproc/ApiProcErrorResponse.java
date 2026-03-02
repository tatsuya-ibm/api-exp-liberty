package jp.sample.dto.apiproc;

/**
 * エラーレスポンスDTO（API-PROC用）
 */
public class ApiProcErrorResponse {
    private String errorCode;
    private String errorMessage;
    
    public ApiProcErrorResponse() {
    }
    
    public ApiProcErrorResponse(String errorCode, String errorMessage) {
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}

// Made with Bob