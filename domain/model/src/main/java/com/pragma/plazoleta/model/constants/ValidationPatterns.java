package com.pragma.plazoleta.model.constants;

public final class ValidationPatterns {

    public static final String ONLY_NUMBERS = "^\\d+$";
    public static final String NOT_ONLY_NUMBERS = "^(?!\\d+$).+$";
    public static final String PHONE = "^\\+?\\d{1,12}$";

    private ValidationPatterns() {
    }

}
