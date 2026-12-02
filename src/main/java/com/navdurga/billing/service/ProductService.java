package com.navdurga.billing.service;

import com.navdurga.billing.dto.CategoryDto;
import com.navdurga.billing.dto.MovementDto;
import com.navdurga.billing.dto.ProductDto;
import com.navdurga.billing.dto.ProductRequest;
import com.navdurga.billing.entity.Category;
import com.navdurga.billing.entity.MovementType;
import com.navdurga.billing.entity.Product;
import com.navdurga.billing.entity.StockMovement;
import com.navdurga.billing.repo.CategoryRepository;
import com.navdurga.billing.repo.ProductRepository;
import com.navdurga.billing.repo.StockMovementRepository;
import com.navdurga.billing.web.ApiException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final CategoryRepository categories;
    private final ProductRepository products;
    private final StockMovementRepository movements;

    public ProductService(CategoryRepository categories, ProductRepository products,
                          StockMovementRepository movements) {
        this.categories = categories;
        this.products = products;
        this.movements = movements;
    }

    // ---------- categories ----------

    @Transactional(readOnly = true)
    public List<CategoryDto> listCategories() {
        return categories.findAllByOrderByNameAsc().stream().map(CategoryDto::from).toList();
    }

    @Transactional
    public CategoryDto createCategory(String name) {
        String clean = name.trim();
        if (categories.findByNameIgnoreCase(clean).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Category \"" + clean + "\" already exists.");
        }
        return CategoryDto.from(categories.save(new Category(clean)));
    }

    // ---------- products ----------

    @Transactional(readOnly = true)
    public List<ProductDto> listProducts() {
        return products.findAllWithCategory().stream().map(ProductDto::from).toList();
    }

    @Transactional
    public ProductDto createProduct(ProductRequest req) {
        Category category = categories.findById(req.categoryId())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Category not found."));
        String name = req.name().trim();
        if (products.existsByCategoryIdAndNameIgnoreCase(category.getId(), name)) {
            throw new ApiException(HttpStatus.CONFLICT, "This product already exists in that category.");
        }

        BigDecimal opening = money(req.openingStock());
        BigDecimal minStock = money(req.minStock());
        Product product = products.save(new Product(category, name, money(req.rate()), opening, minStock));

        if (opening.signum() > 0) {
            movements.save(new StockMovement(product, MovementType.OPENING, opening, null, "Opening stock"));
        }
        return ProductDto.from(product);
    }

    @Transactional
    public ProductDto updateRate(Long id, BigDecimal rate) {
        Product product = lock(id);
        product.setRate(money(rate));
        return ProductDto.from(product);
    }

    /** New stock arrived (purchase). */
    @Transactional
    public ProductDto addStock(Long id, BigDecimal qty, String note) {
        Product product = lock(id);
        BigDecimal add = money(qty);
        product.setStockQty(product.getStockQty().add(add));
        movements.save(new StockMovement(product, MovementType.PURCHASE, add, null, noteOr(note, "Purchase")));
        return ProductDto.from(product);
    }

    /** Manual correction: set the stock to an exact count (e.g. after a physical count). */
    @Transactional
    public ProductDto setStock(Long id, BigDecimal newStock, String note) {
        Product product = lock(id);
        BigDecimal target = money(newStock);
        BigDecimal diff = target.subtract(product.getStockQty());
        if (diff.signum() != 0) {
            product.setStockQty(target);
            movements.save(new StockMovement(product, MovementType.ADJUSTMENT, diff,
                    null, noteOr(note, "Manual correction")));
        }
        return ProductDto.from(product);
    }

    // ---------- stock history ----------

    @Transactional(readOnly = true)
    public List<MovementDto> recentMovements(int limit) {
        int size = Math.min(Math.max(limit, 1), 500);
        return movements.findAll(PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt", "id")))
                .getContent().stream().map(MovementDto::from).toList();
    }

    // ---------- helpers ----------

    private Product lock(Long id) {
        return products.findByIdForUpdate(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));
    }

    private static BigDecimal money(BigDecimal v) {
        return (v == null ? BigDecimal.ZERO : v).setScale(2, RoundingMode.HALF_UP);
    }

    private static String noteOr(String note, String fallback) {
        return note == null || note.isBlank() ? fallback : note.trim();
    }
}
