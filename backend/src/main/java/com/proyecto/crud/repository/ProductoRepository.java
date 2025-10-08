package com.proyecto.crud.repository;

import com.proyecto.crud.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    
    // Buscar por código
    Optional<Producto> findByCodigo(String codigo);
    
    // Buscar por código de barras
    Optional<Producto> findByCodigoBarras(String codigoBarras);
    
    // Buscar todos los productos activos
    List<Producto> findByActivoTrue();
    
    // Buscar todos los productos activos ordenados por nombre
    List<Producto> findByActivoTrueOrderByNombre();
    
    // Buscar todos los productos activos con relaciones cargadas ordenados por nombre
    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.categoria LEFT JOIN FETCH p.proveedor WHERE p.activo = true ORDER BY p.nombre")
    List<Producto> findProductosActivosWithRelations();
    
    // Buscar productos por categoría
    List<Producto> findByCategoriaIdAndActivoTrue(Long categoriaId);
    
    // Buscar productos por proveedor
    List<Producto> findByProveedorIdAndActivoTrue(Long proveedorId);
    
    // Buscar productos por nombre que contenga un texto específico
    @Query("SELECT p FROM Producto p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) AND p.activo = true")
    List<Producto> findByNombreContainingIgnoreCaseAndActivoTrue(@Param("nombre") String nombre);
    
    // Buscar productos por múltiples criterios
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND " +
           "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.codigo) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.codigoBarras) LIKE LOWER(CONCAT('%', :termino, '%')))")
    List<Producto> findByNombreContainingIgnoreCaseOrCodigoContainingOrCodigoBarrasContaining(@Param("termino") String termino1, @Param("termino") String termino2, @Param("termino") String termino3);
    
    // Buscar productos por stock actual
    List<Producto> findByStockActual(Integer stockActual);
    
    // Buscar productos con stock bajo (stock actual <= stock mínimo)
    @Query("SELECT p FROM Producto p WHERE p.stockActual <= p.stockMinimo AND p.activo = true")
    List<Producto> findProductosConStockBajo();
    
    // Buscar productos con stock bajo con relaciones cargadas
    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.categoria LEFT JOIN FETCH p.proveedor WHERE p.stockActual <= p.stockMinimo AND p.activo = true")
    List<Producto> findProductosConStockBajoWithRelations();
    
    // Buscar productos próximos a vencer
    @Query("SELECT p FROM Producto p WHERE p.fechaVencimiento BETWEEN :fechaInicio AND :fechaFin AND p.activo = true")
    List<Producto> findProductosProximosAVencer(@Param("fechaInicio") LocalDate fechaInicio, 
                                                @Param("fechaFin") LocalDate fechaFin);
    
    // Buscar productos vencidos
    @Query("SELECT p FROM Producto p WHERE p.fechaVencimiento < :fecha AND p.activo = true")
    List<Producto> findProductosVencidos(@Param("fecha") LocalDate fecha);
    
    // Buscar productos por rango de precios
    @Query("SELECT p FROM Producto p WHERE p.precioVenta BETWEEN :precioMin AND :precioMax AND p.activo = true")
    List<Producto> findByPrecioVentaBetweenAndActivoTrue(@Param("precioMin") BigDecimal precioMin, 
                                                         @Param("precioMax") BigDecimal precioMax);
    
    // Verificar si existe por código
    boolean existsByCodigo(String codigo);
    
    // Verificar si existe por código de barras
    boolean existsByCodigoBarras(String codigoBarras);
    
    // Verificar si existe un producto con el mismo código (excluyendo un ID específico)
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Producto p " +
           "WHERE p.codigo = :codigo AND (:id IS NULL OR p.id != :id)")
    boolean existsByCodigoAndIdNot(@Param("codigo") String codigo, @Param("id") Long id);
    
    // Verificar si existe un producto con el mismo código de barras (excluyendo un ID específico)
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Producto p " +
           "WHERE p.codigoBarras = :codigoBarras AND (:id IS NULL OR p.id != :id)")
    boolean existsByCodigoBarrasAndIdNot(@Param("codigoBarras") String codigoBarras, @Param("id") Long id);
    
    // Obtener el valor total del inventario
    @Query("SELECT COALESCE(SUM(p.stockActual * p.precioCompra), 0) FROM Producto p WHERE p.activo = true")
    BigDecimal calcularValorTotalInventario();
    
    // Contar productos activos
    @Query("SELECT COUNT(p) FROM Producto p WHERE p.activo = true")
    Long countProductosActivos();
    
    // Obtener todos los productos con sus relaciones cargadas para paginación
    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.categoria LEFT JOIN FETCH p.proveedor")
    List<Producto> findAllWithRelations();
    
    // Obtener un producto por ID con sus relaciones cargadas
    @Query("SELECT p FROM Producto p LEFT JOIN FETCH p.categoria LEFT JOIN FETCH p.proveedor WHERE p.id = :id")
    Optional<Producto> findByIdWithRelations(@Param("id") Long id);
}
