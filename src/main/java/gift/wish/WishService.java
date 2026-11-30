package gift.wish;

import gift.common.ForbiddenException;
import gift.common.NotFoundException;
import gift.member.Member;
import gift.product.Product;
import gift.product.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class WishService {
    private final WishRepository wishRepository;
    private final ProductRepository productRepository;

    public WishService(WishRepository wishRepository, ProductRepository productRepository) {
        this.wishRepository = wishRepository;
        this.productRepository = productRepository;
    }

    public Page<WishResponse> getWishes(Member member, Pageable pageable) {
        return wishRepository.findByMemberId(member.getId(), pageable).map(WishResponse::from);
    }

    public WishAddResult addWish(Member member, WishRequest request) {
        Product product = productRepository
                .findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Product not found. id=" + request.productId()));

        Wish existing = wishRepository
                .findByMemberIdAndProductId(member.getId(), product.getId())
                .orElse(null);
        if (existing != null) {
            return new WishAddResult(WishResponse.from(existing), false);
        }

        Wish saved = wishRepository.save(new Wish(member.getId(), product));
        return new WishAddResult(WishResponse.from(saved), true);
    }

    public void removeWish(Member member, Long id) {
        Wish wish = wishRepository.findById(id).orElseThrow(() -> new NotFoundException("Wish not found. id=" + id));

        if (!wish.getMemberId().equals(member.getId())) {
            throw new ForbiddenException("Wish belongs to another member. id=" + id);
        }

        wishRepository.delete(wish);
    }
}
