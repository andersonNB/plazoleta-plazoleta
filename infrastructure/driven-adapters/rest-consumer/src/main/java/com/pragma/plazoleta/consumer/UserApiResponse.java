package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.model.user.User;

public record UserApiResponse(Long id, String rol, String celular, String correo) {


    public User toDomain() {
        return User.builder()
                .id(id)
                .rol(rol)
                .celular(celular)
                .correo(correo)
                .build();
    }

}
