package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.exception.UserServiceUnavailableException;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserRestConsumer implements UserGateway {

    private static final String USER_BY_ID_PATH = "/api/usuarios/{id}";

    private final RestClient restClient;


    @Override
    @CircuitBreaker(name = "findUserById", fallbackMethod = "findByIdFallback")
    public Optional<User> findById(Long id) {
        try {
            UserApiResponse response = restClient.get()
                    .uri(USER_BY_ID_PATH, id)
                    .retrieve()
                    .body(UserApiResponse.class);
            return Optional.ofNullable(response).map(UserApiResponse::toDomain);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }

    private Optional<User> findByIdFallback(Long id, Throwable error) {
        throw new UserServiceUnavailableException(ErrorMessages.USERS_SERVICE_UNAVAILABLE);
    }
}
