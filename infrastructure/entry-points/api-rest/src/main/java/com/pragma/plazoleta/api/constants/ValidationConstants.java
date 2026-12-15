package com.pragma.plazoleta.api.constants;

public final class ValidationConstants {


    public static final String NAME_REQUIRED = "El nombre es obligatorio";
    public static final String NAME_NOT_ONLY_NUMBERS = "El nombre no puede ser solo números";
    public static final String NIT_REQUIRED = "El NIT es obligatorio";
    public static final String NIT_NUMERIC = "El NIT debe ser numérico";
    public static final String ADDRESS_REQUIRED = "La dirección es obligatoria";
    public static final String PHONE_REQUIRED = "El teléfono es obligatorio";
    public static final String PHONE_FORMAT = "El teléfono debe tener máximo 13 caracteres y puede iniciar con +";
    public static final String LOGO_REQUIRED = "La URL del logo es obligatoria";
    public static final String OWNER_REQUIRED = "El id del propietario es obligatorio";
    public static final String PRICE_REQUIRED = "El precio es obligatorio";
    public static final String PRICE_INTEGER = "El precio debe ser un número entero";
    public static final String DESCRIPTION_REQUIRED = "La descripción es obligatoria";
    public static final String IMAGE_REQUIRED = "La URL de la imagen es obligatoria";
    public static final String CATEGORY_REQUIRED = "La categoría es obligatoria";
    public static final String RESTAURANT_REQUIRED = "El restaurante es obligatorio";
    public static final String EMPLOYEE_REQUIRED = "El id del empleado es obligatorio";
    public static final String INVALID_DATA = "Datos inválidos";
    public static final String STATUS_REQUIRED = "El estado es obligatorio";
    public static final String DISHES_REQUIRED = "El pedido debe tener al menos un plato";
    public static final String DISH_ID_REQUIRED = "El id del plato es obligatorio";
    public static final String QUANTITY_REQUIRED = "La cantidad es obligatoria";
    public static final String QUANTITY_POSITIVE = "La cantidad debe ser mayor que 0";

    public static final String ONLY_NUMBERS = "^\\d+$";
    public static final String NOT_ONLY_NUMBERS = "^(?!\\d+$).+$";
    public static final String PHONE = "^\\+?\\d{1,12}$";

    private ValidationConstants() {
    }
}
