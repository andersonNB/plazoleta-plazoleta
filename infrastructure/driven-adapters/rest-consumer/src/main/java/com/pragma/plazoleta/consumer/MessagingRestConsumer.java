package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.consumer.config.RestConsumerConfig;
import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.exception.MessagingServiceUnavailableException;
import com.pragma.plazoleta.model.notification.gateways.NotificationGateway;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class MessagingRestConsumer implements NotificationGateway {

    private static final String SMS_PATH = "/api/sms";
    private final RestClient restClient;


    public MessagingRestConsumer(RestClient.Builder builder, @Value("${adapter.mensajeria.url}") String url) {
        this.restClient = builder.baseUrl(url)
                .requestInterceptor(RestConsumerConfig.forwardAuthorization())
                .build();
    }

    @Override
    @CircuitBreaker(name = "sendSms", fallbackMethod = "sendSmsFallback")
    public void sendSms(String telefono, String mensaje) {
        restClient.post()
                .uri(SMS_PATH)
                .body(new SmsApiRequest(telefono, mensaje))
                .retrieve()
                .toBodilessEntity();
    }

    private void sendSmsFallback(String telefono, String mensaje, Throwable error) {
        throw new MessagingServiceUnavailableException(ErrorMessages.MESSAGING_SERVICE_UNAVAILABLE);
    }
}
