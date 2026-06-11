package com.aurevita.api.modules.product.service;

import com.aurevita.api.common.exception.ResourceNotFoundException;
import com.aurevita.api.modules.product.dto.*;
import com.aurevita.api.modules.product.entity.Product;
import com.aurevita.api.modules.product.entity.ProductImage;
import com.aurevita.api.modules.product.entity.ProductPrice;
import com.aurevita.api.modules.product.mapper.ProductMapper;
import com.aurevita.api.modules.product.repository.ProductImageRepository;
import com.aurevita.api.modules.product.repository.ProductPriceRepository;
import com.aurevita.api.modules.product.repository.ProductRepository;
import com.aurevita.api.modules.product.support.ProductCategoryHelper;
import com.aurevita.api.modules.product.support.ProductPriceResolver;
import com.aurevita.api.security.SecurityUtils;
import com.aurevita.api.storage.StorageProperties;
import com.aurevita.api.storage.StorageService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private static final Map<String, List<String>> CATEGORY_PREFIXES = Map.of(
            "chas", List.of("CHA"),
            "em-po", List.of("CRE", "WHE"),
            "capsulas", List.of("MUL", "CUR", "Q10", "COL"),
            "bebidas", List.of("ISO"),
            "bebidas-energeticas", List.of("ENE"),
            "outros", List.of()
    );

    private final ProductRepository productRepository;
    private final ProductPriceRepository priceRepository;
    private final ProductImageRepository imageRepository;
    private final ProductMapper mapper;
    private final StorageService storageService;
    private final StorageProperties storageProperties;

    public Page<ProductResponse> findAll(Pageable pageable, String category, String search, Boolean active) {
        Specification<Product> spec = buildSpec(category, search, active);
        return productRepository.findAll(spec, pageable).map(this::toFullResponse);
    }

    public ProductResponse findById(Long id) {
        return toFullResponse(getOrThrow(id));
    }

    public List<String> listCategories() {
        return ProductCategoryHelper.allCategories();
    }

    public Map<String, String> categoryCatalog() {
        return ProductCategoryHelper.categoryCatalog();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse create(ProductRequest request) {
        Product product = mapper.toEntity(request);
        applyCreateDefaults(product);
        return toFullResponse(productRepository.save(product));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getOrThrow(id);
        mapper.updateEntity(request, product);
        return toFullResponse(productRepository.save(product));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        Product product = getOrThrow(id);
        product.setDeleted(true);
        product.setDeletedAt(LocalDateTime.now());
        product.setDeletedUser(SecurityUtils.getCurrentUsername());
        productRepository.save(product);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductPriceResponse addPrice(Long productId, ProductPriceRequest request) {
        getOrThrow(productId);
        ProductPrice price = ProductPrice.builder()
                .idProduct(productId)
                .type(request.getType())
                .price(request.getPrice())
                .recommendedPrice(request.getPrice())
                .build();
        return mapper.toPriceResponse(priceRepository.save(price));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deletePrice(Long priceId) {
        ProductPrice price = priceRepository.findById(priceId)
                .orElseThrow(() -> new ResourceNotFoundException("Preço", priceId));
        price.setDeleted(true);
        price.setDeletedAt(LocalDateTime.now());
        price.setDeletedUser(SecurityUtils.getCurrentUsername());
        priceRepository.save(price);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductImageResponse uploadImage(Long productId, MultipartFile file) {
        getOrThrow(productId);
        String url = storageService.upload(file, "products/" + productId);
        String objectKey = url.replace(storageService.getPublicBaseUrl() + "/", "");

        List<ProductImage> existing = imageRepository.findByIdProductOrderByPositionAsc(productId);
        int order = existing.isEmpty() ? 0 : existing.size();

        ProductImage image = ProductImage.builder()
                .idProduct(productId)
                .objectKey(objectKey)
                .bucket(storageProperties.getBucket())
                .url(url)
                .position(order)
                .isPrimary(existing.isEmpty())
                .build();
        return mapper.toImageResponse(imageRepository.save(image));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteImage(Long imageId) {
        ProductImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Imagem", imageId));
        storageService.delete(image.getObjectKey());
        image.setDeleted(true);
        image.setDeletedAt(LocalDateTime.now());
        image.setDeletedUser(SecurityUtils.getCurrentUsername());
        imageRepository.save(image);
    }

    private Specification<Product> buildSpec(String category, String search, Boolean active) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();

            if (StringUtils.hasText(search)) {
                String pattern = "%" + search.toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("code")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }

            if (StringUtils.hasText(category) && !"outros".equalsIgnoreCase(category)) {
                List<String> prefixes = CATEGORY_PREFIXES.getOrDefault(category.toLowerCase(Locale.ROOT), List.of());
                if (!prefixes.isEmpty()) {
                    var prefixPredicates = new ArrayList<Predicate>();
                    for (String prefix : prefixes) {
                        prefixPredicates.add(cb.like(root.get("code"), prefix + "%"));
                    }
                    predicates.add(cb.or(prefixPredicates.toArray(new Predicate[0])));
                }
            }

            if (Boolean.FALSE.equals(active)) {
                predicates.add(cb.equal(root.get("deleted"), true));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void applyCreateDefaults(Product product) {
        BigDecimal price = BigDecimal.valueOf(29.90);
        product.setContribuitionMargin(new BigDecimal("0.4500"));
        product.setCost(price);
        product.setDirectorPrice(price);
        product.setDistributorPrice(price);
        product.setRepresentantPrice(price);
        product.setSeniorPrice(price);
        product.setVariableExpense(new BigDecimal("2.50"));
        product.setWeight(new BigDecimal("0.300"));
        product.setDiscount(new BigDecimal("0.0500"));
        if (product.getCode() == null || product.getCode().isBlank()) {
            product.setCode("PRD-" + System.currentTimeMillis());
        }
    }

    private ProductResponse toFullResponse(Product product) {
        List<ProductPriceResponse> prices = priceRepository
                .findByIdProduct(product.getId()).stream()
                .map(mapper::toPriceResponse).toList();
        List<ProductImageResponse> images = imageRepository
                .findByIdProductOrderByPositionAsc(product.getId()).stream()
                .map(mapper::toImageResponse).toList();
        ProductResponse base = mapper.toResponseSimple(product);
        String category = ProductCategoryHelper.resolveCategory(product);
        ProductPriceResolver.ResolvedPrice resolved = ProductPriceResolver.resolve(product);
        return ProductResponse.builder()
                .id(base.getId()).name(base.getName()).description(base.getDescription())
                .sku(base.getSku()).brand(base.getBrand()).category(category)
                .unit(base.getUnit() != null ? base.getUnit() : "UN")
                .active(!Boolean.TRUE.equals(product.getDeleted()))
                .price(resolved.price())
                .priceLevel(resolved.priceLevel())
                .priceLevelLabel(resolved.priceLevelLabel())
                .prices(prices).images(images)
                .build();
    }

    private Product getOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", id));
    }
}
