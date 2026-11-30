package com.ecommerce.vuelos.service;

import com.ecommerce.vuelos.dto.PaginaResponse;
import com.ecommerce.vuelos.dto.vuelo.EstadoVueloResponse;
import com.ecommerce.vuelos.dto.vuelo.ResumenPanelResponse;
import com.ecommerce.vuelos.dto.vuelo.VueloRequest;
import com.ecommerce.vuelos.dto.vuelo.VueloResponse;
import com.ecommerce.vuelos.security.UsuarioPrincipal;
import com.ecommerce.vuelos.entity.EstadoVuelo;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface VueloService {

    PaginaResponse<VueloResponse> buscar(String origen, String destino, Long categoriaId, Long claseId,
                               BigDecimal precioMin, BigDecimal precioMax,
                                         LocalDate fechaDesde, LocalDate fechaHasta, Long vendedorId,
                               String texto, PageRequest pageRequest);

    ResumenPanelResponse resumen();

    VueloResponse obtener(Long id);

    VueloResponse crear(VueloRequest request, Long vendedorId);

    VueloResponse actualizar(Long id, VueloRequest request, UsuarioPrincipal principal);

    EstadoVueloResponse cambiarEstado(Long id, EstadoVuelo nuevoEstado, UsuarioPrincipal principal);
}
