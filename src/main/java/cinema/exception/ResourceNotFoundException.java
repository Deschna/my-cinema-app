package cinema.exception;

// Messages are returned to API clients and must not contain sensitive information.
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
