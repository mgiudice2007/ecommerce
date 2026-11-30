package com.ecommerce.vuelos.event;

import com.ecommerce.vuelos.dto.embarque.EmbarqueResponse;

// Los datos van ya copiados porque el mail sale después del commit, en otro hilo
public record PasajeroEmbarcadoEvent(String destinatario, String nombreComprador, EmbarqueResponse embarque) {
}
