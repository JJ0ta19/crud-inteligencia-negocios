package com.proyecto.crud.controller;

import com.proyecto.crud.entity.Categoria;
import com.proyecto.crud.dto.CategoriaDTO;
import com.proyecto.crud.repository.CategoriaRepository;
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
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Gestión de categorías de productos")
@CrossOrigin(origins = "*")
public class CategoriaController {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @GetMapping
    @Operation(summary = "Obtener todas las categorías", description = "Retorna una lista paginada de todas las categorías con conteo de productos")
    public ResponseEntity<Page<CategoriaDTO>> getAllCategorias(Pageable pageable) {
        Page<Categoria> categorias = categoriaRepository.findAll(pageable);
        
        List<CategoriaDTO> categoriasDTO = categorias.getContent().stream()
            .map(categoria -> {
                Long cantidadProductos = categoriaRepository.countProductosByCategoria(categoria.getId());
                return new CategoriaDTO(
                    categoria.getId(),
                    categoria.getNombre(),
                    categoria.getDescripcion(),
                    categoria.getActivo(),
                    cantidadProductos
                );
            })
            .collect(Collectors.toList());
            
        Page<CategoriaDTO> pageDTO = new PageImpl<>(categoriasDTO, pageable, categorias.getTotalElements());
        return ResponseEntity.ok(pageDTO);
    }

    @GetMapping("/activas")
    @Operation(summary = "Obtener categorías activas", description = "Retorna una lista de categorías activas")
    public ResponseEntity<List<Categoria>> getCategoriasActivas() {
        List<Categoria> categorias = categoriaRepository.findByActivoTrueOrderByNombre();
        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría por ID", description = "Retorna una categoría específica por su ID")
    public ResponseEntity<Categoria> getCategoriaById(@PathVariable Long id) {
        Optional<Categoria> categoria = categoriaRepository.findById(id);
        return categoria.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar categorías por nombre", description = "Busca categorías que contengan el texto en el nombre")
    public ResponseEntity<List<Categoria>> buscarCategorias(@RequestParam String nombre) {
        List<Categoria> categorias = categoriaRepository.findByNombreContainingIgnoreCaseAndActivoTrue(nombre);
        return ResponseEntity.ok(categorias);
    }

    @PostMapping
    @Operation(summary = "Crear nueva categoría", description = "Crea una nueva categoría")
    public ResponseEntity<?> createCategoria(@Valid @RequestBody Categoria categoria) {
        try {
            // Verificar si ya existe una categoría con el mismo nombre
            if (categoriaRepository.existsByNombre(categoria.getNombre())) {
                return ResponseEntity.badRequest().body("Ya existe una categoría con este nombre");
            }
            
            categoria.setFechaCreacion(LocalDateTime.now());
            categoria.setActivo(true);
            Categoria savedCategoria = categoriaRepository.save(categoria);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCategoria);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear la categoría: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría", description = "Actualiza una categoría existente")
    public ResponseEntity<?> updateCategoria(@PathVariable Long id, @Valid @RequestBody Categoria categoriaDetails) {
        try {
            Optional<Categoria> optionalCategoria = categoriaRepository.findById(id);
            if (optionalCategoria.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Categoria categoria = optionalCategoria.get();
            
            // Verificar si el nuevo nombre ya existe (excluyendo la categoría actual)
            if (!categoria.getNombre().equals(categoriaDetails.getNombre()) && 
                categoriaRepository.existsByNombre(categoriaDetails.getNombre())) {
                return ResponseEntity.badRequest().body("Ya existe una categoría con este nombre");
            }

            categoria.setNombre(categoriaDetails.getNombre());
            categoria.setDescripcion(categoriaDetails.getDescripcion());
            categoria.setActivo(categoriaDetails.getActivo());
            categoria.setFechaActualizacion(LocalDateTime.now());

            Categoria updatedCategoria = categoriaRepository.save(categoria);
            return ResponseEntity.ok(updatedCategoria);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar la categoría: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría", description = "Elimina físicamente una categoría inactiva")
    public ResponseEntity<?> deleteCategoria(@PathVariable Long id) {
        try {
            Optional<Categoria> optionalCategoria = categoriaRepository.findById(id);
            if (optionalCategoria.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Categoria categoria = optionalCategoria.get();
            
            // Solo permitir eliminar categorías inactivas
            if (categoria.getActivo()) {
                return ResponseEntity.badRequest()
                    .body("No se puede eliminar una categoría activa. Primero desactívala desde el botón editar.");
            }

            // Verificar si la categoría tiene productos asociados
            long productosAsociados = categoriaRepository.countProductosByCategoria(id);
            if (productosAsociados > 0) {
                return ResponseEntity.badRequest()
                    .body("No se puede eliminar la categoría porque tiene " + productosAsociados + " productos asociados");
            }

            categoriaRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al eliminar la categoría: " + e.getMessage());
        }
    }

    @PatchMapping("/{id}/activar")
    @Operation(summary = "Activar categoría", description = "Activa una categoría previamente desactivada")
    public ResponseEntity<?> activarCategoria(@PathVariable Long id) {
        try {
            Optional<Categoria> optionalCategoria = categoriaRepository.findById(id);
            if (optionalCategoria.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Categoria categoria = optionalCategoria.get();
            categoria.setActivo(true);
            categoria.setFechaActualizacion(LocalDateTime.now());
            categoriaRepository.save(categoria);

            return ResponseEntity.ok().body("Categoría activada correctamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al activar la categoría: " + e.getMessage());
        }
    }
}
