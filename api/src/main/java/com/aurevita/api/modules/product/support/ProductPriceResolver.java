package com.aurevita.api.modules.product.support;

import com.aurevita.api.modules.product.entity.Product;
import com.aurevita.api.security.CustomUserDetails;
import com.aurevita.api.security.SecurityUtils;

import java.math.BigDecimal;

public final class ProductPriceResolver {

    private ProductPriceResolver() {}

    public record ResolvedPrice(BigDecimal price, String priceLevel, String priceLevelLabel) {}

    public static ResolvedPrice resolve(Product product) {
        CustomUserDetails user = SecurityUtils.getCurrentUser();
        String role = user != null ? user.getType() : "REPRESENTANT";

        return switch (role) {
            case "ADMIN", "REPRESENTANT" -> new ResolvedPrice(
                    product.getRepresentantPrice(), "REPRESENTANT", "Tabela Representante");
            case "DISTRIBUTOR" -> new ResolvedPrice(
                    product.getDistributorPrice(), "DISTRIBUTOR", "Tabela Distribuidor");
            case "DIRECTOR" -> new ResolvedPrice(
                    product.getDirectorPrice(), "DIRECTOR", "Tabela Diretor");
            case "SENIOR" -> new ResolvedPrice(
                    product.getSeniorPrice(), "SENIOR", "Tabela Diretor Sênior");
            default -> new ResolvedPrice(
                    product.getRepresentantPrice(), "REPRESENTANT", "Tabela Representante");
        };
    }
}
