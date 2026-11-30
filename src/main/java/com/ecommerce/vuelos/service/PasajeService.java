package com.ecommerce.vuelos.service;

import com.ecommerce.vuelos.dto.carrito.PasajeroRequest;
import com.ecommerce.vuelos.entity.Carrito;
import com.ecommerce.vuelos.entity.ItemCarrito;
import com.ecommerce.vuelos.entity.ItemOrden;
import com.ecommerce.vuelos.entity.Pasaje;

import java.util.List;
import java.util.Map;

public interface PasajeService {

    Map<Long, List<PasajeroRequest>> validar(Carrito carrito, List<PasajeroRequest> pasajeros);

    List<Pasaje> crearPasajes(ItemOrden itemOrden, ItemCarrito item, List<PasajeroRequest> pasajeros);
}
