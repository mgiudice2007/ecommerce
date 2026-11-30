package com.ecommerce.vuelos.service;

import com.ecommerce.vuelos.dto.auth.ActualizarPerfilRequest;
import com.ecommerce.vuelos.dto.auth.RegisterRequest;
import com.ecommerce.vuelos.dto.auth.UsuarioResponse;

public interface AuthService {

    UsuarioResponse registrar(RegisterRequest request);

    UsuarioResponse registrarAdministrador(RegisterRequest request);

    UsuarioResponse actualizarPerfil(Long usuarioId, ActualizarPerfilRequest request);
}
