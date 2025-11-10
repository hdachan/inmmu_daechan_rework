package inmuu.membermanagement.exception;

public class InvalidSessionPurchaseException extends BusinessException {

    private static final String DEFAULT_CODE = "SESSION_PURCHASE_DENIED";

    public InvalidSessionPurchaseException(String message) {
        super(DEFAULT_CODE, message);
    }
}
