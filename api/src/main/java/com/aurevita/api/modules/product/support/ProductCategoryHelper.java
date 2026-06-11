package com.aurevita.api.modules.product.support;

import com.aurevita.api.modules.product.entity.Product;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ProductCategoryHelper {

    private static final Map<String, String> PREFIX_CATEGORY = Map.of(
            "CHA", "Chás",
            "ISO", "Bebidas",
            "CRE", "Em Pó",
            "WHE", "Em Pó",
            "MUL", "Cápsulas",
            "CUR", "Cápsulas",
            "Q10", "Cápsulas",
            "COL", "Cápsulas",
            "ENE", "Bebidas Energéticas"
    );

    private ProductCategoryHelper() {}

    public static String resolveCategory(Product product) {
        if (product == null || product.getCode() == null) {
            return "Outros";
        }
        String prefix = product.getCode().split("-")[0].toUpperCase(Locale.ROOT);
        return PREFIX_CATEGORY.getOrDefault(prefix, "Outros");
    }

    public static String toSlug(String category) {
        return category.toLowerCase(Locale.ROOT)
                .replace(" ", "-")
                .replace("á", "a").replace("ã", "a")
                .replace("é", "e").replace("í", "i")
                .replace("ó", "o").replace("ú", "u")
                .replace("ç", "c");
    }

    public static List<String> allCategories() {
        return List.of("Chás", "Em Pó", "Cápsulas", "Bebidas", "Bebidas Energéticas", "Outros");
    }

    public static Map<String, String> categoryCatalog() {
        Map<String, String> catalog = new LinkedHashMap<>();
        for (String category : allCategories()) {
            catalog.put(toSlug(category), category);
        }
        return catalog;
    }
}
