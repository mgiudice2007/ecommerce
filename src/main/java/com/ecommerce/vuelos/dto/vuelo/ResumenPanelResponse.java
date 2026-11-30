package com.ecommerce.vuelos.dto.vuelo;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ResumenPanelResponse {
    private long vuelos;
    private long asientosVendidos;
    private long asientosTotales;
}
