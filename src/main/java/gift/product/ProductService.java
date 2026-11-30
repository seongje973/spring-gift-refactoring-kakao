package gift.product;

import gift.category.Category;
import gift.category.CategoryRepository;
import gift.common.NotFoundException;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public Page<ProductResponse> getProducts(Pageable pageable) {
        return productRepository.findAll(pageable).map(ProductResponse::from);
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public ProductResponse getProduct(Long id) {
        Product product =
                productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found. id=" + id));
        return ProductResponse.from(product);
    }

    public ProductResponse createProduct(ProductRequest request) {
        validateName(request.name());

        Category category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found. id=" + request.categoryId()));

        Product saved = productRepository.save(request.toEntity(category));
        return ProductResponse.from(saved);
    }

    public ProductResponse updateProduct(Long id, ProductRequest request) {
        validateName(request.name());

        Category category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found. id=" + request.categoryId()));

        Product product =
                productRepository.findById(id).orElseThrow(() -> new NotFoundException("Product not found. id=" + id));

        product.update(request.name(), request.price(), request.imageUrl(), category);
        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    /**
     * Admin screen allows "카카오" in product names. Errors are returned, not thrown, so the screen can show them.
     */
    public List<String> validateNameForAdmin(String name) {
        return ProductNameValidator.validate(name, true);
    }

    public Product getProductForAdmin(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new NoSuchElementException("상품이 존재하지 않습니다. id=" + id));
    }

    public void createProductForAdmin(String name, int price, String imageUrl, Long categoryId) {
        Category category = getCategoryForAdmin(categoryId);
        productRepository.save(new Product(name, price, imageUrl, category));
    }

    public void updateProductForAdmin(Product product, String name, int price, String imageUrl, Long categoryId) {
        Category category = getCategoryForAdmin(categoryId);
        product.update(name, price, imageUrl, category);
        productRepository.save(product);
    }

    private Category getCategoryForAdmin(Long categoryId) {
        return categoryRepository
                .findById(categoryId)
                .orElseThrow(() -> new NoSuchElementException("카테고리가 존재하지 않습니다. id=" + categoryId));
    }

    private void validateName(String name) {
        List<String> errors = ProductNameValidator.validate(name);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join(", ", errors));
        }
    }
}
