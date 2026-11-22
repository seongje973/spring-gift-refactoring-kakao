package gift.wish;

import gift.member.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class WishService {
    private final WishRepository wishRepository;

    public WishService(WishRepository wishRepository) {
        this.wishRepository = wishRepository;
    }

    public Page<WishResponse> getWishes(Member member, Pageable pageable) {
        return wishRepository.findByMemberId(member.getId(), pageable).map(WishResponse::from);
    }
}
