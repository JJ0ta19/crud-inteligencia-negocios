package com.proyecto.crud.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/")
@Tag(name = "Información", description = "Información general de la API")
public class HomeController {

    @GetMapping
    @Operation(summary = "Información de la API", description = "Retorna información básica sobre la API del sistema de inventario")
    public ResponseEntity<Map<String, Object>> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("aplicacion", "Sistema de Inventario para Supermercado");
        response.put("version", "1.0.0");
        response.put("descripcion", "API REST para gestión de inventario con categorías, proveedores y productos");
        response.put("timestamp", LocalDateTime.now());
        response.put("endpoints", Map.of(
            "categorias", "/api/categorias",
            "proveedores", "/api/proveedores", 
            "productos", "/api/productos",
            "documentacion", "/swagger-ui.html",
            "api-docs", "/api-docs"
        ));
        response.put("estado", "Activo");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Estado de salud", description = "Verifica que la API esté funcionando correctamente")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("estado", "OK");
        response.put("timestamp", LocalDateTime.now());
        response.put("uptime", "Aplicación funcionando correctamente");
        return ResponseEntity.ok(response);
    }
}
