package gift.common;

/**
 * Thrown by services when the requested resource does not exist. Mapped to 404 with an empty body.
 * Does not extend IllegalArgumentException or NoSuchElementException so existing handlers stay unaffected.
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
