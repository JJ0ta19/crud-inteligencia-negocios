package com.proyecto.crud.controller;

import com.proyecto.crud.entity.Producto;
import com.proyecto.crud.entity.Proveedor;
import com.proyecto.crud.repository.ProductoRepository;
import com.proyecto.crud.repository.CategoriaRepository;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "API para gestión de productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @GetMapping
    @Operation(summary = "Obtener todos los productos", description = "Retorna una lista paginada de productos con sus relaciones")
    public ResponseEntity<Page<Producto>> getAllProductos(Pageable pageable) {
        // Primero obtenemos todos los productos con sus relaciones
        List<Producto> productosConRelaciones = productoRepository.findAllWithRelations();
        
        // Aplicamos la paginación manualmente
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), productosConRelaciones.size());
        
        List<Producto> productosPaginados = productosConRelaciones.subList(start, end);
        
        Page<Producto> productos = new PageImpl<>(productosPaginados, pageable, productosConRelaciones.size());
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/activos")
    @Operation(summary = "Obtener productos activos", description = "Retorna una lista de productos activos")
    public ResponseEntity<List<Producto>> getProductosActivos() {
        List<Producto> productos = productoRepository.findProductosActivosWithRelations();
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID", description = "Retorna un producto específico por su ID con sus relaciones")
    public ResponseEntity<Producto> getProductoById(@PathVariable Long id) {
        Optional<Producto> producto = productoRepository.findByIdWithRelations(id);
        return producto.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar productos", description = "Busca productos por nombre, código o código de barras")
    public ResponseEntity<List<Producto>> buscarProductos(@RequestParam String termino) {
        List<Producto> productos = productoRepository.findByNombreContainingIgnoreCaseOrCodigoContainingOrCodigoBarrasContaining(termino, termino, termino);
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/categoria/{categoriaId}")
    @Operation(summary = "Obtener productos por categoría", description = "Retorna productos de una categoría específica")
    public ResponseEntity<List<Producto>> getProductosByCategoria(@PathVariable Long categoriaId) {
        List<Producto> productos = productoRepository.findByCategoriaIdAndActivoTrue(categoriaId);
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/proveedor/{proveedorId}")
    @Operation(summary = "Obtener productos por proveedor", description = "Retorna productos de un proveedor específico")
    public ResponseEntity<List<Producto>> getProductosByProveedor(@PathVariable Long proveedorId) {
        List<Producto> productos = productoRepository.findByProveedorIdAndActivoTrue(proveedorId);
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/stock-bajo")
    @Operation(summary = "Obtener productos con stock bajo", description = "Retorna productos cuyo stock actual es menor o igual al stock mínimo")
    public ResponseEntity<List<Producto>> getProductosConStockBajo() {
        List<Producto> productos = productoRepository.findProductosConStockBajoWithRelations();
        return ResponseEntity.ok(productos);
    }

    @PostMapping
    @Operation(summary = "Crear producto", description = "Crea un nuevo producto")
    public ResponseEntity<?> createProducto(@Valid @RequestBody Producto producto) {
        try {
            // Validar código único
            if (productoRepository.existsByCodigo(producto.getCodigo())) {
                return ResponseEntity.badRequest().body("Ya existe un producto con este código");
            }

            // Validar código de barras único (si se proporciona)
            if (producto.getCodigoBarras() != null && 
                !producto.getCodigoBarras().trim().isEmpty() &&
                productoRepository.existsByCodigoBarras(producto.getCodigoBarras())) {
                return ResponseEntity.badRequest().body("Ya existe un producto con este código de barras");
            }

            // Cargar la categoría completa desde la base de datos
            var categoria = categoriaRepository.findById(producto.getCategoria().getId())
                .orElseThrow(() -> new RuntimeException("La categoría especificada no existe"));

            // Cargar el proveedor completo desde la base de datos (opcional)
            Proveedor proveedor = null;
            if (producto.getProveedor() != null && producto.getProveedor().getId() != null) {
                proveedor = proveedorRepository.findById(producto.getProveedor().getId())
                    .orElseThrow(() -> new RuntimeException("El proveedor especificado no existe"));
            }

            // Configurar relaciones y metadatos
            producto.setCategoria(categoria);
            producto.setProveedor(proveedor);
            producto.setFechaCreacion(LocalDateTime.now());
            producto.setActivo(true);

            Producto savedProducto = productoRepository.save(producto);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedProducto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al crear el producto: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto", description = "Actualiza un producto existente")
    public ResponseEntity<?> updateProducto(@PathVariable Long id, @Valid @RequestBody Producto productoDetails) {
        try {
            Optional<Producto> optionalProducto = productoRepository.findByIdWithRelations(id);
            if (!optionalProducto.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            Producto producto = optionalProducto.get();

            // Validar código único (excluyendo el producto actual)
            if (!productoDetails.getCodigo().equals(producto.getCodigo()) &&
                productoRepository.existsByCodigo(productoDetails.getCodigo())) {
                return ResponseEntity.badRequest().body("Ya existe un producto con este código");
            }

            // Validar código de barras único (excluyendo el producto actual)
            if (productoDetails.getCodigoBarras() != null && 
                !productoDetails.getCodigoBarras().equals(producto.getCodigoBarras()) &&
                productoRepository.existsByCodigoBarras(productoDetails.getCodigoBarras())) {
                return ResponseEntity.badRequest().body("Ya existe un producto con este código de barras");
            }
            
            // Cargar la categoría completa desde la base de datos
            var categoria = categoriaRepository.findById(productoDetails.getCategoria().getId())
                .orElseThrow(() -> new RuntimeException("La categoría especificada no existe"));
            
            // Cargar el proveedor completo desde la base de datos (opcional)
            Proveedor proveedor = null;
            if (productoDetails.getProveedor() != null && productoDetails.getProveedor().getId() != null) {
                proveedor = proveedorRepository.findById(productoDetails.getProveedor().getId())
                    .orElseThrow(() -> new RuntimeException("El proveedor especificado no existe"));
            }

            // Actualizar campos
            producto.setCodigo(productoDetails.getCodigo());
            producto.setCodigoBarras(productoDetails.getCodigoBarras());
            producto.setNombre(productoDetails.getNombre());
            producto.setDescripcion(productoDetails.getDescripcion());
            producto.setPrecioCompra(productoDetails.getPrecioCompra());
            producto.setPrecioVenta(productoDetails.getPrecioVenta());
            producto.setStockActual(productoDetails.getStockActual());
            producto.setStockMinimo(productoDetails.getStockMinimo());
            producto.setStockMaximo(productoDetails.getStockMaximo());
            producto.setUnidadMedida(productoDetails.getUnidadMedida());
            producto.setFechaVencimiento(productoDetails.getFechaVencimiento());
            producto.setCategoria(categoria);
            producto.setProveedor(proveedor);
            producto.setActivo(productoDetails.getActivo());
            producto.setFechaActualizacion(LocalDateTime.now());

            Producto updatedProducto = productoRepository.save(producto);
            return ResponseEntity.ok(updatedProducto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al actualizar el producto: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto", description = "Elimina físicamente un producto de la base de datos")
    public ResponseEntity<?> deleteProducto(@PathVariable Long id) {
        try {
            Optional<Producto> optionalProducto = productoRepository.findByIdWithRelations(id);
            if (!optionalProducto.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            productoRepository.deleteById(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al eliminar el producto: " + e.getMessage());
        }
    }

    @PatchMapping("/{id}/toggle-activo")
    @Operation(summary = "Cambiar estado del producto", description = "Activa o desactiva un producto")
    public ResponseEntity<?> toggleProductoActivo(@PathVariable Long id) {
        try {
            Optional<Producto> optionalProducto = productoRepository.findByIdWithRelations(id);
            if (!optionalProducto.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            Producto producto = optionalProducto.get();
            producto.setActivo(!producto.getActivo());
            producto.setFechaActualizacion(LocalDateTime.now());
            
            Producto updatedProducto = productoRepository.save(producto);
            return ResponseEntity.ok(updatedProducto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al cambiar el estado del producto: " + e.getMessage());
        }
    }

    @GetMapping("/estadisticas")
    @Operation(summary = "Obtener estadísticas de productos", description = "Retorna estadísticas generales de productos")
    public ResponseEntity<?> getEstadisticasProductos() {
        try {
            Long totalProductos = productoRepository.countProductosActivos();
            BigDecimal valorInventario = productoRepository.calcularValorTotalInventario();
            List<Producto> productosStockBajo = productoRepository.findProductosConStockBajo();

            var estadisticas = new Object() {
                public final Long totalProductosActivos = totalProductos;
                public final BigDecimal valorTotalInventario = valorInventario;
                public final Integer productosConStockBajo = productosStockBajo.size();
            };

            return ResponseEntity.ok(estadisticas);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al obtener estadísticas: " + e.getMessage());
        }
    }
}