package com.ecommerce.vuelos.service;

import com.ecommerce.vuelos.dto.orden.OrdenResponse;

public interface OrdenPdfService {

    byte[] ordenDeCompra(OrdenResponse orden, String nombreCliente, String emailCliente);
}
