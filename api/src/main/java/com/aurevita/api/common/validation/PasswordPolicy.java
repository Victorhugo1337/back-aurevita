package com.aurevita.api.common.validation;

public final class PasswordPolicy {

    public static final String REGEX =
            "^(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?`~]).+$";

    public static final String MESSAGE =
            "Senha deve conter ao menos uma letra maiúscula, um número e um caractere especial";

    private PasswordPolicy() {}
}
