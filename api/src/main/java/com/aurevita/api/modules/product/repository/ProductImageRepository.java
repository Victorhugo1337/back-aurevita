package com.aurevita.api.modules.product.repository;

import com.aurevita.api.modules.product.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByIdProductOrderByPositionAsc(Long idProduct);
}
