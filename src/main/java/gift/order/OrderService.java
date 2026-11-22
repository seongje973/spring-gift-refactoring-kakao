package gift.order;

import gift.member.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Page<OrderResponse> getOrders(Member member, Pageable pageable) {
        return orderRepository.findByMemberId(member.getId(), pageable).map(OrderResponse::from);
    }
}
