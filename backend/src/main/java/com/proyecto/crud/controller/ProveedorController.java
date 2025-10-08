package com.proyecto.crud.controller;

import com.proyecto.crud.entity.Proveedor;
import com.proyecto.crud.dto.ProveedorDTO;
import com.proyecto.crud.repository.ProveedorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/proveedores")
@Tag(name = "Proveedores", description = "Gestión de proveedores")
@CrossOrigin(origins = "*")
public class ProveedorController {

    @Autowired
    private ProveedorRepository proveedorRepository;

    @GetMapping
    @Operation(summary = "Obtener todos los proveedores", description = "Retorna una lista paginada de todos los proveedores con conteo de productos")
    public ResponseEntity<Page<ProveedorDTO>> getAllProveedores(Pageable pageable) {
        Page<Proveedor> proveedores = proveedorRepository.findAll(pageable);
        
        List<ProveedorDTO> proveedoresDTO = proveedores.getContent().stream()
            .map(proveedor -> {
                Long cantidadProductos = proveedorRepository.countProductosByProveedor(proveedor.getId());
                return new ProveedorDTO(proveedor, cantidadProductos);
            })
            .collect(Collectors.toList());
            
        Page<ProveedorDTO> pageDTO = new PageImpl<>(proveedoresDTO, pageable, proveedores.getTotalElements());
        return ResponseEntity.ok(pageDTO);
    }

    @GetMapping("/activos")
    @Operation(summary = "Obtener proveedores activos", description = "Retorna una lista de proveedores activos")
    public ResponseEntity<List<Proveedor>> getProveedoresActivos() {
        List<Proveedor> proveedores = proveedorRepository.findByActivoTrueOrderByNombre();
        return ResponseEntity.ok(proveedores);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener proveedor por ID", description = "Retorna un proveedor específico por su ID")
    public ResponseEntity<Proveedor> getProveedorById(@PathVariable Long id) {
        Optional<Proveedor> proveedor = proveedorRepository.findById(id);
        return proveedor.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar proveedores", description = "Busca proveedores por nombre, RUC/NIT o ciudad")
    public ResponseEntity<List<Proveedor>> buscarProveedores(@RequestParam String termino) {
        List<Proveedor> proveedores = proveedorRepository.findByNombreContainingIgnoreCaseOrRucNitContainingOrCiudadContainingIgnoreCase(termino, termino, termino);
        return ResponseEntity.ok(proveedores);
    }

    @GetMapping("/pais/{pais}")
    @Operation(summary = "Obtener proveedores por país", description = "Retorna proveedores de un país específico")
    public ResponseEntity<List<Proveedor>> getProveedoresByPais(@PathVariable String pais) {
        List<Proveedor> proveedores = proveedorRepository.findByPaisIgnoreCaseAndActivoTrue(pais);
        return ResponseEntity.ok(proveedores);
    }

    @PostMapping
    @Operation(summary = "Crear nuevo proveedor", description = "Crea un nuevo proveedor")
    public ResponseEntity<?> createProveedor(@Valid @RequestBody Proveedor proveedor) {
        try {
            // Verificar si ya existe un proveedor con el mismo RUC/NIT
            if (proveedor.getRucNit() != null && proveedorRepository.existsByRucNit(proveedor.getRucNit())) {
                return ResponseEntity.badRequest().body("Ya existe un proveedor con este RUC/NIT");
            }
            
            proveedor.setFechaCreacion(LocalDateTime.now());
            proveedor.setActivo(true);
            Proveedor savedProveedor = proveedorRepository.save(proveedor);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedProveedor);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear el proveedor: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar proveedor", description = "Actualiza un proveedor existente")
    public ResponseEntity<?> updateProveedor(@PathVariable Long id, @Valid @RequestBody Proveedor proveedorDetails) {
        try {
            Optional<Proveedor> optionalProveedor = proveedorRepository.findById(id);
            if (optionalProveedor.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Proveedor proveedor = optionalProveedor.get();
            
            // Verificar si el nuevo RUC/NIT ya existe (excluyendo el proveedor actual)
            if (proveedorDetails.getRucNit() != null && 
                !proveedorDetails.getRucNit().equals(proveedor.getRucNit()) && 
                proveedorRepository.existsByRucNit(proveedorDetails.getRucNit())) {
                return ResponseEntity.badRequest().body("Ya existe un proveedor con este RUC/NIT");
            }

            proveedor.setNombre(proveedorDetails.getNombre());
            proveedor.setRucNit(proveedorDetails.getRucNit());
            proveedor.setTelefono(proveedorDetails.getTelefono());
            proveedor.setEmail(proveedorDetails.getEmail());
            proveedor.setDireccion(proveedorDetails.getDireccion());
            proveedor.setCiudad(proveedorDetails.getCiudad());
            proveedor.setPais(proveedorDetails.getPais());
            proveedor.setActivo(proveedorDetails.getActivo());
            proveedor.setFechaActualizacion(LocalDateTime.now());

            Proveedor updatedProveedor = proveedorRepository.save(proveedor);
            return ResponseEntity.ok(updatedProveedor);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar el proveedor: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar proveedor", description = "Elimina físicamente un proveedor de la base de datos")
    public ResponseEntity<?> deleteProveedor(@PathVariable Long id) {
        try {
            Optional<Proveedor> optionalProveedor = proveedorRepository.findById(id);
            if (optionalProveedor.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            // Verificar si el proveedor tiene productos asociados
            long productosAsociados = proveedorRepository.countProductosByProveedor(id);
            if (productosAsociados > 0) {
                return ResponseEntity.badRequest()
                    .body("No se puede eliminar el proveedor porque tiene " + productosAsociados + " productos asociados");
            }

            proveedorRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al eliminar el proveedor: " + e.getMessage());
        }
    }

    @PatchMapping("/{id}/activar")
    @Operation(summary = "Activar proveedor", description = "Activa un proveedor previamente desactivado")
    public ResponseEntity<?> activarProveedor(@PathVariable Long id) {
        try {
            Optional<Proveedor> optionalProveedor = proveedorRepository.findById(id);
            if (optionalProveedor.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Proveedor proveedor = optionalProveedor.get();
            proveedor.setActivo(true);
            proveedor.setFechaActualizacion(LocalDateTime.now());
            proveedorRepository.save(proveedor);

            return ResponseEntity.ok().body("Proveedor activado correctamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al activar el proveedor: " + e.getMessage());
        }
    }
}
