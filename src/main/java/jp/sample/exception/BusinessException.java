package jp.sample.exception;

/**
 * ビジネス例外クラス
 */
public class BusinessException extends RuntimeException {
    private final String errorCode;
    
    // エラーコード定数
    public static final String ERROR_CIF_NOT_FOUND = "0001";
    public static final String ERROR_ACCOUNT_NOT_FOUND = "0002";
    public static final String ERROR_BALANCE_FAILED = "0003";
    public static final String ERROR_HISTORY_FAILED = "0004";
    public static final String ERROR_TRANSFER_FAILED = "0005";
    public static final String ERROR_MISSING_PARAMETER = "0006";
    public static final String ERROR_API_PROC_CONNECTION = "0007";
    public static final String ERROR_SYSTEM = "9999";
    
    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public BusinessException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}

// Made with Bob