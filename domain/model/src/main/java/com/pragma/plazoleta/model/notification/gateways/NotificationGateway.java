package com.pragma.plazoleta.model.notification.gateways;

public interface NotificationGateway {

    void sendSms(String telefono, String mensaje);
}
