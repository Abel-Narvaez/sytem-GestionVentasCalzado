package com.calzadosdlopez.calzados_api.application.service;

import com.calzadosdlopez.calzados_api.application.dto.request.AuthenticationRequest;
import com.calzadosdlopez.calzados_api.application.dto.request.RegisterRequest;
import com.calzadosdlopez.calzados_api.application.dto.response.AuthenticationResponse;

public interface IAuthService {

    AuthenticationResponse register(RegisterRequest request);

    AuthenticationResponse authenticate(AuthenticationRequest request);

    // Recibe el token completo (con el "Bearer " ya removido)
    // Extrae el JTI y lo agrega a la blacklist
    void logout(String token);
}