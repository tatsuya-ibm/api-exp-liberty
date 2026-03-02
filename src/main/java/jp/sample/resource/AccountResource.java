package jp.sample.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.sample.dto.response.AccountInfoResponse;
import jp.sample.dto.response.ErrorResponse;
import jp.sample.exception.BusinessException;
import jp.sample.service.AccountService;

/**
 * 口座情報リソース
 */
@Path("/account")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AccountResource {
    
    @Inject
    private AccountService accountService;
    
    /**
     * 口座情報を取得
     * GET /api/account/info?cifNumber={cifNumber}
     */
    @GET
    @Path("/info")
    public Response getAccountInfo(@QueryParam("cifNumber") String cifNumber) {
        try {
            AccountInfoResponse response = accountService.getAccountInfo(cifNumber);
            return Response.ok(response).build();
        } catch (BusinessException e) {
            ErrorResponse error = new ErrorResponse(e.getErrorCode(), e.getMessage());
            int status = getHttpStatus(e.getErrorCode());
            return Response.status(status).entity(error).build();
        } catch (Exception e) {
            ErrorResponse error = new ErrorResponse(
                BusinessException.ERROR_SYSTEM,
                "システムエラーが発生しました"
            );
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(error).build();
        }
    }
    
    /**
     * エラーコードからHTTPステータスコードを取得
     */
    private int getHttpStatus(String errorCode) {
        return switch (errorCode) {
            case BusinessException.ERROR_CIF_NOT_FOUND,
                 BusinessException.ERROR_ACCOUNT_NOT_FOUND -> Response.Status.NOT_FOUND.getStatusCode();
            case BusinessException.ERROR_MISSING_PARAMETER,
                 BusinessException.ERROR_TRANSFER_FAILED -> Response.Status.BAD_REQUEST.getStatusCode();
            case BusinessException.ERROR_API_PROC_CONNECTION -> Response.Status.SERVICE_UNAVAILABLE.getStatusCode();
            case BusinessException.ERROR_BALANCE_FAILED,
                 BusinessException.ERROR_HISTORY_FAILED -> Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
            default -> Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
        };
    }
}

// Made with Bob