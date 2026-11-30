package com.ecommerce.vuelos.controller;

import com.ecommerce.vuelos.dto.carrito.ActualizarCantidadRequest;
import com.ecommerce.vuelos.dto.carrito.AsientosRequest;
import com.ecommerce.vuelos.dto.carrito.CarritoResponse;
import com.ecommerce.vuelos.dto.carrito.CheckoutRequest;
import com.ecommerce.vuelos.dto.carrito.ItemCarritoRequest;
import com.ecommerce.vuelos.dto.carrito.PasajesRequest;
import com.ecommerce.vuelos.dto.orden.OrdenResponse;
import com.ecommerce.vuelos.security.UsuarioPrincipal;
import com.ecommerce.vuelos.service.CarritoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carrito")
public class CarritoController {

    @Autowired
    private CarritoService carritoService;

    @GetMapping
    public ResponseEntity<CarritoResponse> obtener(@AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(carritoService.obtenerCarrito(principal.getId()));
    }

    @PostMapping("/items")
    public ResponseEntity<CarritoResponse> agregarItem(@AuthenticationPrincipal UsuarioPrincipal principal,
                                                         @Valid @RequestBody ItemCarritoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carritoService.agregarItem(principal.getId(), request));
    }

    @PostMapping("/pasajes")
    public ResponseEntity<CarritoResponse> agregarPasajes(@AuthenticationPrincipal UsuarioPrincipal principal,
                                                          @Valid @RequestBody PasajesRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carritoService.agregarPasajes(principal.getId(), request));
    }

    @PutMapping("/asientos")
    public ResponseEntity<CarritoResponse> elegirAsientos(@AuthenticationPrincipal UsuarioPrincipal principal,
                                                          @Valid @RequestBody AsientosRequest request) {
        return ResponseEntity.ok(carritoService.elegirAsientos(principal.getId(), request));
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CarritoResponse> actualizarItem(@AuthenticationPrincipal UsuarioPrincipal principal,
                                                            @PathVariable Long itemId,
                                                            @Valid @RequestBody ActualizarCantidadRequest request) {
        return ResponseEntity.ok(carritoService.actualizarItem(principal.getId(), itemId, request.getCantidad()));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CarritoResponse> eliminarItem(@AuthenticationPrincipal UsuarioPrincipal principal,
                                                          @PathVariable Long itemId) {
        return ResponseEntity.ok(carritoService.eliminarItem(principal.getId(), itemId));
    }

    @PostMapping("/pasajeros/validar")
    public ResponseEntity<Void> validarPasajeros(@AuthenticationPrincipal UsuarioPrincipal principal,
                                                 @Valid @RequestBody CheckoutRequest request) {
        carritoService.validarPasajeros(principal.getId(), request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrdenResponse> checkout(@AuthenticationPrincipal UsuarioPrincipal principal,
                                                  @Valid @RequestBody(required = false) CheckoutRequest request) {
        // El body es opcional: sin body (o sin millas) se paga todo con plata
        CheckoutRequest pedido = request == null ? new CheckoutRequest() : request;
        return ResponseEntity.status(HttpStatus.CREATED).body(carritoService.checkout(principal.getId(), pedido));
    }
}
