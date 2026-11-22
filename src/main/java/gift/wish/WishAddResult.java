package gift.wish;

/**
 * Result of adding a wish. created is false when the product was already in the member's wishes.
 */
public record WishAddResult(WishResponse wish, boolean created) {
}
