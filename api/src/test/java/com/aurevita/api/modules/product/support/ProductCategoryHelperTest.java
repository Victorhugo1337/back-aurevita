package com.aurevita.api.modules.product.support;

import com.aurevita.api.modules.product.entity.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ProductCategoryHelperTest {

    @Test
    @DisplayName("Resolve categoria pelo prefixo do código SKU")
    void resolveCategory_byCodePrefix() {
        Product cha = Product.builder().code("CHA-003").title("Fit Mix").build();
        Product whey = Product.builder().code("WHE-007").title("Whey").build();

        assertThat(ProductCategoryHelper.resolveCategory(cha)).isEqualTo("Chás");
        assertThat(ProductCategoryHelper.resolveCategory(whey)).isEqualTo("Em Pó");
    }

    @Test
    @DisplayName("Gera slug consistente para filtros da API")
    void toSlug_normalizesAccents() {
        assertThat(ProductCategoryHelper.toSlug("Bebidas Energéticas"))
                .isEqualTo("bebidas-energeticas");
    }

    @Test
    @DisplayName("Catálogo contém categorias usadas pelo front")
    void categoryCatalog_containsExpectedSlugs() {
        assertThat(ProductCategoryHelper.categoryCatalog())
                .containsKeys("chas", "em-po", "capsulas", "bebidas");
    }
}
