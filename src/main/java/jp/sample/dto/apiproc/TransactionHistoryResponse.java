package jp.sample.dto.apiproc;

import jakarta.json.bind.annotation.JsonbProperty;
import java.util.List;

/**
 * 入出金履歴レスポンスDTO（API-PROC用）
 */
public class TransactionHistoryResponse {
    @JsonbProperty("histories")
    private List<TransactionHistoryItem> histories;
    
    public TransactionHistoryResponse() {
    }
    
    public TransactionHistoryResponse(List<TransactionHistoryItem> histories) {
        this.histories = histories;
    }
    
    public List<TransactionHistoryItem> getHistories() {
        return histories;
    }
    
    public void setHistories(List<TransactionHistoryItem> histories) {
        this.histories = histories;
    }
}

// Made with Bob