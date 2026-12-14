package com.pragma.plazoleta.model.constants;

public final class ErrorMessages {

    public static final String RESTAURANT_NOT_FOUND = "El restaurante no existe";
    public static final String DISH_NOT_FOUND = "El plato no existe";
    public static final String CATEGORY_NOT_FOUND = "La categoría no existe";
    public static final String OWNER_NOT_FOUND = "El propietario no existe";
    public static final String USER_IS_NOT_OWNER = "El usuario no tiene rol PROPIETARIO";
    public static final String NOT_RESTAURANT_OWNER = "No eres el propietario de este restaurante";
    public static final String NIT_ALREADY_EXISTS = "Ya existe un restaurante con ese NIT";
    public static final String INVALID_PRICE = "El precio debe ser mayor que 0";
    public static final String USERS_SERVICE_UNAVAILABLE = "El servicio de usuarios no está disponible";
    public static final String INVALID_PAGINATION = "La página debe ser mayor o igual a 0 y el tamaño mayor a 0";

    private ErrorMessages() {

    }

}
