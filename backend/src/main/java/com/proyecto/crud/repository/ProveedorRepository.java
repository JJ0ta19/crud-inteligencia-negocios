package com.proyecto.crud.repository;

import com.proyecto.crud.entity.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Long> {
    
    // Buscar por RUC/NIT
    Optional<Proveedor> findByRucNit(String rucNit);
    
    // Buscar por email
    Optional<Proveedor> findByEmailIgnoreCase(String email);
    
    // Buscar todos los proveedores activos
    List<Proveedor> findByActivoTrue();
    
    // Buscar todos los proveedores activos ordenados por nombre
    List<Proveedor> findByActivoTrueOrderByNombre();
    
    // Buscar proveedores por nombre que contenga un texto específico
    @Query("SELECT p FROM Proveedor p WHERE LOWER(p.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')) AND p.activo = true")
    List<Proveedor> findByNombreContainingIgnoreCaseAndActivoTrue(@Param("nombre") String nombre);
    
    // Buscar proveedores por múltiples criterios
    @Query("SELECT p FROM Proveedor p WHERE p.activo = true AND " +
           "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.rucNit) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           "LOWER(p.ciudad) LIKE LOWER(CONCAT('%', :termino, '%')))")
    List<Proveedor> findByNombreContainingIgnoreCaseOrRucNitContainingOrCiudadContainingIgnoreCase(@Param("termino") String termino1, @Param("termino") String termino2, @Param("termino") String termino3);
    
    // Buscar proveedores por ciudad
    List<Proveedor> findByCiudadIgnoreCaseAndActivoTrue(String ciudad);
    
    // Buscar proveedores por país
    List<Proveedor> findByPaisIgnoreCaseAndActivoTrue(String pais);
    
    // Verificar si existe por RUC/NIT
    boolean existsByRucNit(String rucNit);
    
    // Contar productos por proveedor
    @Query("SELECT COUNT(p) FROM Producto p WHERE p.proveedor.id = :proveedorId AND p.activo = true")
    Long countProductosByProveedor(@Param("proveedorId") Long proveedorId);
    
    // Verificar si existe un proveedor con el mismo RUC/NIT (excluyendo un ID específico)
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Proveedor p " +
           "WHERE p.rucNit = :rucNit AND (:id IS NULL OR p.id != :id)")
    boolean existsByRucNitAndIdNot(@Param("rucNit") String rucNit, @Param("id") Long id);
    
    // Verificar si existe un proveedor con el mismo email (excluyendo un ID específico)
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Proveedor p " +
           "WHERE LOWER(p.email) = LOWER(:email) AND (:id IS NULL OR p.id != :id)")
    boolean existsByEmailIgnoreCaseAndIdNot(@Param("email") String email, @Param("id") Long id);
}
