package gift.option;

import gift.common.NotFoundException;
import gift.product.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OptionService {
    private final OptionRepository optionRepository;
    private final ProductRepository productRepository;

    public OptionService(OptionRepository optionRepository, ProductRepository productRepository) {
        this.optionRepository = optionRepository;
        this.productRepository = productRepository;
    }

    public List<OptionResponse> getOptions(Long productId) {
        productRepository.findById(productId)
            .orElseThrow(() -> new NotFoundException("Product not found. id=" + productId));

        return optionRepository.findByProductId(productId).stream()
            .map(OptionResponse::from)
            .collect(Collectors.toList());
    }
}
