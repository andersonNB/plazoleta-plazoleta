package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.consumer.config.RestConsumerConfig;
import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
public class TraceabilityRestConsumer implements TraceabilityGateway {

    private static final String TRACEABILITY_PATH = "/api/trazabilidad";

    private final RestClient restClient;


    public TraceabilityRestConsumer(RestClient.Builder builder,
                                    @Value("${adapter.trazabilidad.url}") String url) {

        this.restClient = builder.baseUrl(url)
                .requestInterceptor(RestConsumerConfig.forwardAuthorization())
                .build();

    }

    @Override
    @CircuitBreaker(name = "registerTraceability", fallbackMethod = "registerFallback")
    public void register(Traceability traceability) {

        restClient.post()
                .uri(TRACEABILITY_PATH)
                .body(TraceabilityApiRequest.from(traceability))
                .retrieve()
                .toBodilessEntity();

    }

    private void registerFallback(Traceability traceability, Throwable error) {
        log.warn("No se registró la trazabilidad del pedido {} ({}):{}",
                traceability.getIdPedido(),
                traceability.getEstadoNuevo(),
                error.getMessage()
        );
    }
}
