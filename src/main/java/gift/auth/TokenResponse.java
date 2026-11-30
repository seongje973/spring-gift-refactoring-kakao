package gift.auth;

/**
 * Response containing a login token (a signed JWT issued by this service).
 *
 * @author brian.kim
 * @since 1.0
 */
public record TokenResponse(String token) {}
