package com.ecommerce.vuelos.event;

import java.time.LocalDateTime;
import java.util.List;

// Los datos van ya copiados porque el mail sale después del commit, en otro hilo
public record VueloModificadoEvent(Motivo motivo, String numeroVuelo, String origen, String destino,
                                   LocalDateTime salida, LocalDateTime llegada,
                                   LocalDateTime salidaAnterior, LocalDateTime llegadaAnterior,
                                   List<Comprador> compradores) {

    public enum Motivo {
        DEMORADO,
        NORMALIZADO,
        CANCELADO,
        REPROGRAMADO
    }

    // Al que compró, que puede no ser el que viaja
    public record Comprador(String mail, String nombre) {
    }
}
