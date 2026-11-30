package com.ecommerce.vuelos.service;

import com.ecommerce.vuelos.event.OrdenConfirmadaEvent;
import com.ecommerce.vuelos.event.PasajeroEmbarcadoEvent;
import com.ecommerce.vuelos.event.VueloModificadoEvent;

public interface MailService {

    // Corre después del commit y en otro hilo: si falla el mail, la compra queda igual
    void enviarConfirmacionCompra(OrdenConfirmadaEvent evento);

    void enviarBuenViaje(PasajeroEmbarcadoEvent evento);

    void enviarAvisoVuelo(VueloModificadoEvent evento);
}
