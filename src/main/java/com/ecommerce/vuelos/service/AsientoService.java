package com.ecommerce.vuelos.service;

import com.ecommerce.vuelos.dto.vuelo.MapaAsientosResponse;
import com.ecommerce.vuelos.entity.Disponibilidad;

import java.util.List;
import java.util.Set;

public interface AsientoService {

    MapaAsientosResponse mapa(Long disponibilidadId);

    List<String> codigos(Disponibilidad disponibilidad);

    Set<String> ocupados(Long disponibilidadId);
}
