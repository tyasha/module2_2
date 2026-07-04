package exception;

public class WriterHasPostsException extends RuntimeException {
    public WriterHasPostsException(String message) {
        super(message);
    }
}
