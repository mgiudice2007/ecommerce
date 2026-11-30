package com.ecommerce.vuelos.service;

import com.ecommerce.vuelos.dto.usuario.CambiarRolRequest;
import com.ecommerce.vuelos.dto.usuario.UsuarioAdminResponse;

import java.util.List;

public interface UsuarioService {

    List<UsuarioAdminResponse> listar();

    UsuarioAdminResponse cambiarRol(Long usuarioId, CambiarRolRequest request, Long adminId);
}
