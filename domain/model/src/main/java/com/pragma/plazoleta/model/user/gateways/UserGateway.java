package com.pragma.plazoleta.model.user.gateways;

import com.pragma.plazoleta.model.user.User;

import java.util.Optional;

public interface UserGateway {

    Optional<User> findById(Long id);

}
