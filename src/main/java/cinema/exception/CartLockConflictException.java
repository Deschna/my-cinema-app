package cinema.exception;

public class CartLockConflictException extends RuntimeException {
    public CartLockConflictException(Throwable cause) {
        super("Could not lock the shopping cart", cause);
    }
}
