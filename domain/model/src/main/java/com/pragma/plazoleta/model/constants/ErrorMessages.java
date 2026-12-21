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
    public static final String ORDER_IN_PROGRESS = "Ya tienes un pedido en proceso";
    public static final String DISHES_NOT_FOUND = "Uno o más platos no existen";
    public static final String DISH_NOT_AVAILABLE = "Uno o más platos no están disponibles";
    public static final String DISHES_FROM_OTHER_RESTAURANT = "Todos los platos deben ser del restaurante del pedido";

    public static final String NAME_REQUIRED = "El nombre es obligatorio";
    public static final String NAME_NOT_ONLY_NUMBERS = "El nombre no puede ser solo números";
    public static final String NIT_REQUIRED = "El NIT es obligatorio";
    public static final String NIT_NUMERIC = "El NIT debe ser numérico";
    public static final String ADDRESS_REQUIRED = "La dirección es obligatoria";
    public static final String PHONE_REQUIRED = "El teléfono es obligatorio";
    public static final String PHONE_FORMAT = "El teléfono debe tener máximo 13 caracteres y puede iniciar con +";
    public static final String LOGO_REQUIRED = "La URL del logo es obligatoria";
    public static final String OWNER_REQUIRED = "El id del propietario es obligatorio";
    public static final String DESCRIPTION_REQUIRED = "La descripción es obligatoria";
    public static final String IMAGE_REQUIRED = "La URL de la imagen es obligatoria";
    public static final String CATEGORY_REQUIRED = "La categoría es obligatoria";
    public static final String RESTAURANT_REQUIRED = "El restaurante es obligatorio";
    public static final String EMPLOYEE_REQUIRED = "El id del empleado es obligatorio";
    public static final String STATUS_REQUIRED = "El estado es obligatorio";
    public static final String DISHES_REQUIRED = "El pedido debe tener al menos un plato";
    public static final String DISH_ID_REQUIRED = "El id del plato es obligatorio";
    public static final String INVALID_QUANTITY = "La cantidad debe ser mayor que 0";
    public static final String EMPLOYEE_WITHOUT_RESTAURANT = "El empleado no tiene un restaurante asignado";
    public static final String ORDER_NOT_FOUND = "El pedido no existe";
    public static final String ORDER_FROM_OTHER_RESTAURANT = "El pedido no es de tu restaurante";
    public static final String INVALID_STATUS_CHANGE = "No se puede pasar el pedido de %s a %s";
    public static final String ORDER_STATUS_CHANGED = "El pedido cambió de estado, vuelve a consultarlo";
    public static final String ORDER_NOT_ASSIGNED_TO_YOU = "El pedido no está asignado a ti";
    public static final String CLIENT_NOT_FOUND = "El cliente del pedido no existe";
    public static final String MESSAGING_SERVICE_UNAVAILABLE = "No se pudo avisar al cliente, intenta de nuevo";
    public static final String PIN_REQUIRED = "El PIN es obligatorio";
    public static final String INVALID_PIN = "El PIN no es correcto";
    public static final String ORDER_CANNOT_BE_CANCELLED = "Lo sentimos, tu pedido ya está en preparación y no puede cancelarse";
    public static final String ORDER_FROM_OTHER_CLIENT = "El pedido no es tuyo";
    public static final String TRACEABILITY_SERVICE_UNAVAILABLE = "No se pudo consultar la trazabilidad, intenta de nuevo";


    private ErrorMessages() {

    }

}
