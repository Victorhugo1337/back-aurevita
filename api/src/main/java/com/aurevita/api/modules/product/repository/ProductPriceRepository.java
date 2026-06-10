package com.aurevita.api.modules.product.repository;

import com.aurevita.api.modules.product.entity.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductPriceRepository extends JpaRepository<ProductPrice, Long> {

    List<ProductPrice> findByIdProduct(Long idProduct);

    void deleteByIdProduct(Long idProduct);
}
