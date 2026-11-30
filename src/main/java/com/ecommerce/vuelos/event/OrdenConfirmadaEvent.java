package com.ecommerce.vuelos.event;

import com.ecommerce.vuelos.dto.orden.OrdenResponse;

// Los datos van ya copiados porque el mail sale después del commit, en otro hilo
public record OrdenConfirmadaEvent(String destinatario, String nombre, OrdenResponse orden) {
}
