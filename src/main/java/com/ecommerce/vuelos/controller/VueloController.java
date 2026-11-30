package com.ecommerce.vuelos.controller;

import com.ecommerce.vuelos.dto.PaginaResponse;
import com.ecommerce.vuelos.dto.vuelo.CambiarEstadoRequest;
import com.ecommerce.vuelos.dto.vuelo.EstadoVueloResponse;
import com.ecommerce.vuelos.dto.vuelo.ResumenPanelResponse;
import com.ecommerce.vuelos.dto.vuelo.VueloRequest;
import com.ecommerce.vuelos.dto.vuelo.VueloResponse;
import com.ecommerce.vuelos.security.UsuarioPrincipal;
import com.ecommerce.vuelos.service.VueloService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/vuelos")
public class VueloController {

    @Autowired
    private VueloService vueloService;

    private static final int MAXIMO_POR_PAGINA = 100;

    @GetMapping
    public ResponseEntity<PaginaResponse<VueloResponse>> buscar(
            @RequestParam(required = false) String origen,
            @RequestParam(required = false) String destino,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long claseId,
            @RequestParam(required = false) BigDecimal precioMin,
            @RequestParam(required = false) BigDecimal precioMax,
            @RequestParam(required = false) LocalDate fechaDesde,
            @RequestParam(required = false) LocalDate fechaHasta,
            @RequestParam(required = false) Long vendedorId,
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {

        // Sin pagina se devuelve la primera, y nunca mas de MAXIMO_POR_PAGINA vuelos juntos.
        // Ordenados por id: un vuelo nuevo siempre cae al final
        PageRequest pageRequest = PageRequest.of(
                page == null ? 0 : Math.max(page, 0),
                size == null ? MAXIMO_POR_PAGINA : Math.min(Math.max(size, 1), MAXIMO_POR_PAGINA),
                Sort.by("id"));

        return ResponseEntity.ok(vueloService.buscar(
                origen, destino, categoriaId, claseId, precioMin, precioMax, fechaDesde, fechaHasta, vendedorId,
                texto, pageRequest));
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenPanelResponse> resumen() {
        return ResponseEntity.ok(vueloService.resumen());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VueloResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(vueloService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<VueloResponse> crear(@Valid @RequestBody VueloRequest request,
                                               @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vueloService.crear(request, principal.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VueloResponse> actualizar(@PathVariable Long id,
                                                    @Valid @RequestBody VueloRequest request,
                                                    @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(vueloService.actualizar(id, request, principal));
    }

    // La baja es lógica: es un PATCH, no un DELETE
    @PatchMapping("/{id}/estado")
    public ResponseEntity<EstadoVueloResponse> cambiarEstado(@PathVariable Long id,
                                                             @Valid @RequestBody CambiarEstadoRequest request,
                                                             @AuthenticationPrincipal UsuarioPrincipal principal) {
        return ResponseEntity.ok(vueloService.cambiarEstado(id, request.getEstado(), principal));
    }
}
