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
import com.aurevita.api.security.SecurityUtils;
import com.aurevita.api.storage.StorageProperties;
import com.aurevita.api.storage.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductPriceRepository priceRepository;
    private final ProductImageRepository imageRepository;
    private final ProductMapper mapper;
    private final StorageService storageService;
    private final StorageProperties storageProperties;

    public Page<ProductResponse> findAll(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::toFullResponse);
    }

    public ProductResponse findById(Long id) {
        return toFullResponse(getOrThrow(id));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ProductResponse create(ProductRequest request) {
        return mapper.toResponseSimple(productRepository.save(mapper.toEntity(request)));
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
    public ProductImageResponse uploadImage(Long productId, MultipartFile file) {
        getOrThrow(productId);
        String url = storageService.upload(file, "products/" + productId);
        String objectKey = url.replace(storageService.getPublicBaseUrl() + "/", "");

        List<ProductImage> existing = imageRepository.findByIdProductOrderByPositionAsc(productId);
        int order = existing.isEmpty() ? 1 : existing.size() + 1;

        ProductImage image = ProductImage.builder()
                .idProduct(productId)
                .objectKey(objectKey)
                .bucket(storageProperties.getBucket())
                .url(url)
                .position(order)
                .build();
        return mapper.toImageResponse(imageRepository.save(image));
    }

    @Transactional
    public void deleteImage(Long imageId) {
        ProductImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Imagem", imageId));
        storageService.delete(image.getObjectKey());
        image.setDeleted(true);
        image.setDeletedAt(LocalDateTime.now());
        image.setDeletedUser(SecurityUtils.getCurrentUsername());
        imageRepository.save(image);
    }

    private ProductResponse toFullResponse(Product product) {
        List<ProductPriceResponse> prices = priceRepository
                .findByIdProduct(product.getId()).stream()
                .map(mapper::toPriceResponse).toList();
        List<ProductImageResponse> images = imageRepository
                .findByIdProductOrderByPositionAsc(product.getId()).stream()
                .map(mapper::toImageResponse).toList();
        ProductResponse base = mapper.toResponseSimple(product);
        return ProductResponse.builder()
                .id(base.getId()).name(base.getName()).description(base.getDescription())
                .sku(base.getSku()).brand(base.getBrand()).category(base.getCategory())
                .unit(base.getUnit()).active(base.getActive()).price(base.getPrice())
                .prices(prices).images(images)
                .build();
    }

    private Product getOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", id));
    }
}
