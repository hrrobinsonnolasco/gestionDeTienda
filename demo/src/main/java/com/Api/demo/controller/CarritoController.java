package com.Api.demo.controller;

import com.Api.demo.dto.*;
import com.Api.demo.service.CarritoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carrito")
@Tag(name = "Carrito", description = "Carrito del usuario autenticado")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping
    public ResponseEntity<CarritoResponseDTO> getMiCarrito() {
        return ResponseEntity.ok(carritoService.getMiCarrito());
    }

    @PostMapping("/items")
    public ResponseEntity<CarritoLineaResponseDTO> agregar(@Valid @RequestBody CarritoItemRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carritoService.agregarItem(request));
    }

    @PatchMapping("/items/{id}")
    public ResponseEntity<CarritoLineaResponseDTO> actualizarCantidad(
            @PathVariable Long id,
            @Valid @RequestBody CarritoCantidadRequestDTO request) {
        return ResponseEntity.ok(carritoService.actualizarCantidad(id, request));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        carritoService.eliminarItem(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> vaciar() {
        carritoService.vaciarCarrito();
        return ResponseEntity.noContent().build();
    }
}