package com.ecommerce.vuelos.service;

import com.ecommerce.vuelos.dto.carrito.AsientosRequest;
import com.ecommerce.vuelos.dto.carrito.CarritoResponse;
import com.ecommerce.vuelos.dto.carrito.CheckoutRequest;
import com.ecommerce.vuelos.dto.carrito.ItemCarritoRequest;
import com.ecommerce.vuelos.dto.carrito.PasajesRequest;
import com.ecommerce.vuelos.dto.orden.OrdenResponse;

public interface CarritoService {

    CarritoResponse obtenerCarrito(Long usuarioId);

    CarritoResponse agregarItem(Long usuarioId, ItemCarritoRequest request);

    CarritoResponse agregarPasajes(Long usuarioId, PasajesRequest request);

    CarritoResponse elegirAsientos(Long usuarioId, AsientosRequest request);

    CarritoResponse actualizarItem(Long usuarioId, Long itemId, Integer cantidad);

    CarritoResponse eliminarItem(Long usuarioId, Long itemId);

    void validarPasajeros(Long usuarioId, CheckoutRequest request);

    OrdenResponse checkout(Long usuarioId, CheckoutRequest request);
}
