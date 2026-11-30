package gift.common;

/**
 * Thrown by services when the member is not allowed to touch the resource. Mapped to 403 with an empty body.
 * Does not extend IllegalArgumentException or NoSuchElementException so existing handlers stay unaffected.
 */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
