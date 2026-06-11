package com.aurevita.api.modules.admin.support;

import org.springframework.util.StringUtils;

public final class HierarchyAddressDefaults {

    private HierarchyAddressDefaults() {}

    public static String address(String value) {
        return StringUtils.hasText(value) ? value.trim() : "A definir";
    }

    public static String number(String value) {
        return StringUtils.hasText(value) ? value.trim() : "S/N";
    }

    public static String district(String value) {
        return StringUtils.hasText(value) ? value.trim() : "Centro";
    }

    public static String zipCode(String value) {
        return StringUtils.hasText(value) ? value.trim() : "00000-000";
    }

    public static String city(String value) {
        return StringUtils.hasText(value) ? value.trim() : "A definir";
    }

    public static String state(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase() : "SP";
    }
}
